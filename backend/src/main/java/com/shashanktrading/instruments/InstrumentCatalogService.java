package com.shashanktrading.instruments;

import com.shashanktrading.config.UpstoxProperties;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import jakarta.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.GZIPInputStream;

@Service
public class InstrumentCatalogService {

    private static final Logger log = LoggerFactory.getLogger(InstrumentCatalogService.class);

    private final WebClient webClient;
    private final UpstoxProperties upstoxProperties;

    private final Map<String, String> nseEquitySymbolToKey = new ConcurrentHashMap<>();

    public InstrumentCatalogService(WebClient webClient, UpstoxProperties upstoxProperties) {
        this.webClient = webClient;
        this.upstoxProperties = upstoxProperties;
    }

    @PostConstruct
    public void loadAsync() {
        new Thread(this::reload, "instrument-catalog-load").start();
    }

    /**
     * Reload instrument master from configured gzip CSV URL (best-effort).
     */
    public void reload() {
        String url = upstoxProperties.instrumentsCsvUrl();
        if (url == null || url.isBlank()) {
            log.info("Instrument catalog: no instruments-csv-url configured, skipping load");
            return;
        }
        try {
            byte[] gz = webClient.get().uri(url).retrieve().bodyToMono(byte[].class).block();
            if (gz == null || gz.length == 0) {
                log.warn("Instrument catalog: empty response from {}", url);
                return;
            }
            Map<String, String> next = new ConcurrentHashMap<>();
            try (GZIPInputStream gis = new GZIPInputStream(new java.io.ByteArrayInputStream(gz));
                    CSVParser parser = CSVFormat.DEFAULT
                            .builder()
                            .setHeader()
                            .setSkipHeaderRecord(true)
                            .setIgnoreHeaderCase(true)
                            .setTrim(true)
                            .build()
                            .parse(new BufferedReader(new InputStreamReader(gis, StandardCharsets.UTF_8)))) {
                for (CSVRecord r : parser) {
                    String segment = val(r, "segment");
                    if (segment == null || !segment.equalsIgnoreCase("NSE_EQ")) {
                        continue;
                    }
                    String sym = val(r, "tradingsymbol");
                    String ik = val(r, "instrument_key");
                    if (sym != null && ik != null) {
                        next.put(sym.toUpperCase(Locale.ROOT), ik);
                    }
                }
            }
            nseEquitySymbolToKey.clear();
            nseEquitySymbolToKey.putAll(next);
            log.info("Instrument catalog loaded {} NSE_EQ instruments", nseEquitySymbolToKey.size());
        } catch (Exception e) {
            log.warn("Instrument catalog load failed (place orders can still use instrument_token directly): {}", e.toString());
        }
    }

    public Optional<String> resolveNseEquitySymbol(String tradingSymbol) {
        if (tradingSymbol == null || tradingSymbol.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(nseEquitySymbolToKey.get(tradingSymbol.trim().toUpperCase(Locale.ROOT)));
    }

    private static String val(CSVRecord r, String col) {
        try {
            String v = r.get(col);
            return v != null && !v.isBlank() ? v : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
