package com.shashanktrading.bot;

import com.shashanktrading.broker.BrokerVendorId;
import com.shashanktrading.broker.dto.LtpQuote;
import com.shashanktrading.config.BotProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Rule-of-thumb momentum check vs previous close and day volume (not investment advice).
 */
@Component
public class SimpleMomentumAnalyzer implements MarketAnalyzer {

    @Override
    public List<TradeProposalDraft> propose(
            BrokerVendorId vendor, Map<String, LtpQuote> quotesByInstrumentKey, BotProperties botProperties) {

        List<TradeProposalDraft> out = new ArrayList<>();
        Instant expiresAt = Instant.now().plus(15, ChronoUnit.MINUTES);
        BigDecimal threshold = botProperties.momentumThresholdPercent();

        for (Map.Entry<String, LtpQuote> e : quotesByInstrumentKey.entrySet()) {
            LtpQuote q = e.getValue();
            if (q.lastPrice() == null || q.previousClose() == null) {
                continue;
            }
            if (q.previousClose().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            if (q.volume() <= 0) {
                continue;
            }

            BigDecimal movePct = q.lastPrice()
                    .subtract(q.previousClose())
                    .divide(q.previousClose(), 6, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));

            if (movePct.compareTo(threshold) < 0) {
                continue;
            }

            String ik = q.instrumentToken() != null ? q.instrumentToken() : normalizeKey(e.getKey());

            String rationale = String.format(
                    Locale.ROOT,
                    "Momentum vs prev close: %.4f%% (threshold %.4f%%), volume=%d — illustrative rule only.",
                    movePct.doubleValue(),
                    threshold.doubleValue(),
                    q.volume());

            BigDecimal confidence = movePct.min(BigDecimal.valueOf(99)).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);

            out.add(new TradeProposalDraft(
                    vendor,
                    ik,
                    null,
                    "BUY",
                    botProperties.defaultProposalQuantity(),
                    "I",
                    "MARKET",
                    null,
                    rationale,
                    confidence,
                    expiresAt));
        }
        return out;
    }

    private static String normalizeKey(String k) {
        return k.replace(':', '|');
    }
}
