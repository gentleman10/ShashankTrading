package com.shashanktrading.broker.upstox;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shashanktrading.broker.BrokerException;
import com.shashanktrading.broker.BrokerTradingGateway;
import com.shashanktrading.broker.BrokerVendorId;
import com.shashanktrading.broker.dto.*;
import com.shashanktrading.config.UpstoxProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

@Component
public class UpstoxBrokerAdapter implements BrokerTradingGateway {

    private final WebClient webClient;
    private final UpstoxProperties props;
    private final ObjectMapper objectMapper;

    public UpstoxBrokerAdapter(WebClient webClient, UpstoxProperties props, ObjectMapper objectMapper) {
        this.webClient = webClient;
        this.props = props;
        this.objectMapper = objectMapper;
    }

    @Override
    public BrokerVendorId vendorId() {
        return BrokerVendorId.UPSTOX;
    }

    @Override
    public PlaceOrderResult placeOrder(String accessToken, PlaceOrderCommand command) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("quantity", command.quantity());
        body.put("product", command.product() == ProductType.INTRADAY ? "I" : "D");
        body.put("validity", "DAY");
        body.put("price", command.limitPrice() != null ? command.limitPrice().doubleValue() : 0);
        body.put("tag", command.tag() != null ? command.tag() : "shashank-trading-api");
        body.put("instrument_token", command.instrumentToken());
        body.put("order_type", upstoxOrderType(command.orderType()));
        body.put("transaction_type", command.side().name());
        body.put("disclosed_quantity", 0);
        body.put("trigger_price", command.triggerPrice() != null ? command.triggerPrice().doubleValue() : 0);
        body.put("is_amo", command.amo());

        JsonNode root = postJson(props.orderBaseUrl(), "/v2/order/place", accessToken, body);
        throwIfError(root);
        JsonNode data = root.get("data");
        String orderId = text(data, "order_id");
        if (orderId == null) {
            orderId = text(root, "order_id");
        }
        if (orderId == null) {
            throw new BrokerException("UPSTOX_PARSE", "Place order response missing order_id: " + root);
        }
        return new PlaceOrderResult(orderId, root.path("status").asText());
    }

    private static String upstoxOrderType(NormalizedOrderType t) {
        return switch (t) {
            case MARKET -> "MARKET";
            case LIMIT -> "LIMIT";
            case SL -> "SL";
            case SL_M -> "SL-M";
        };
    }

    @Override
    public List<NormalizedOrder> listOrders(String accessToken, OrderQuery query) {
        JsonNode root = getJson(props.apiBaseUrl(), "/v2/order/retrieve-all", accessToken, Map.of());
        throwIfError(root);
        JsonNode data = root.get("data");
        if (data == null || !data.isArray()) {
            return List.of();
        }
        List<NormalizedOrder> out = new ArrayList<>();
        for (JsonNode o : data) {
            if (query.status() != null && !query.status().isBlank()) {
                String st = text(o, "status");
                if (st == null || !st.equalsIgnoreCase(query.status().trim())) {
                    continue;
                }
            }
            out.add(mapOrder(o));
        }
        return out;
    }

    @Override
    public List<NormalizedTrade> listTrades(String accessToken, TradeQuery query) {
        JsonNode root = getJson(props.apiBaseUrl(), "/v2/order/trades/get-trades-for-day", accessToken, Map.of());
        throwIfError(root);
        JsonNode data = root.get("data");
        if (data == null || !data.isArray()) {
            return List.of();
        }
        List<NormalizedTrade> out = new ArrayList<>();
        for (JsonNode t : data) {
            out.add(mapTrade(t));
        }
        return out;
    }

    @Override
    public PortfolioSnapshot getPortfolio(String accessToken) {
        JsonNode root = getJson(props.apiBaseUrl(), "/v2/portfolio/short-term-positions", accessToken, Map.of());
        throwIfError(root);
        JsonNode data = root.get("data");
        if (data == null || !data.isArray()) {
            return new PortfolioSnapshot(List.of());
        }
        List<PositionRow> rows = new ArrayList<>();
        for (JsonNode p : data) {
            rows.add(new PositionRow(
                    text(p, "instrument_token"),
                    firstNonBlank(text(p, "trading_symbol"), text(p, "tradingsymbol")),
                    text(p, "exchange"),
                    text(p, "product"),
                    intOrZero(p, "quantity"),
                    bigDecimal(p, "average_price"),
                    bigDecimal(p, "last_price"),
                    bigDecimal(p, "pnl"),
                    bigDecimal(p, "unrealised"),
                    bigDecimal(p, "realised")
            ));
        }
        return new PortfolioSnapshot(rows);
    }

    @Override
    public Map<String, LtpQuote> getLtpQuotes(String accessToken, Collection<String> instrumentKeys) {
        if (instrumentKeys == null || instrumentKeys.isEmpty()) {
            return Map.of();
        }
        String joined = String.join(",", instrumentKeys);
        String path = UriComponentsBuilder.fromPath("/v3/market-quote/ltp")
                .queryParam("instrument_key", joined)
                .encode(StandardCharsets.UTF_8)
                .toUriString();

        JsonNode root = getRawPath(props.apiBaseUrl(), path, accessToken);
        throwIfError(root);
        JsonNode data = root.get("data");
        if (data == null || !data.isObject()) {
            return Map.of();
        }
        Map<String, LtpQuote> map = new LinkedHashMap<>();
        data.fields().forEachRemaining(e -> {
            String key = normalizeInstrumentKey(e.getKey());
            JsonNode q = e.getValue();
            map.put(key, new LtpQuote(
                    text(q, "instrument_token"),
                    bigDecimal(q, "last_price"),
                    bigDecimal(q, "cp"),
                    q.path("volume").asLong(0),
                    q.path("ltq").asLong(0)
            ));
        });
        return map;
    }

    private JsonNode getRawPath(String base, String pathAndQuery, String accessToken) {
        try {
            String response = webClient.get()
                    .uri(base + pathAndQuery)
                    .headers(h -> {
                        h.setBearerAuth(accessToken);
                        h.setAccept(List.of(MediaType.APPLICATION_JSON));
                        h.setContentType(MediaType.APPLICATION_JSON);
                    })
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            return objectMapper.readTree(response);
        } catch (WebClientResponseException e) {
            throw brokerHttp("UPSTOX_HTTP", e);
        } catch (Exception e) {
            throw new BrokerException("UPSTOX_NETWORK", e.getMessage(), e);
        }
    }

    private JsonNode getJson(String base, String path, String accessToken, Map<String, String> query) {
        UriComponentsBuilder b = UriComponentsBuilder.fromPath(path);
        query.forEach(b::queryParam);
        String uri = b.encode(StandardCharsets.UTF_8).toUriString();
        return getRawPath(base, uri, accessToken);
    }

    private JsonNode postJson(String base, String path, String accessToken, Map<String, Object> body) {
        try {
            String response = webClient.post()
                    .uri(base + path)
                    .headers(h -> {
                        h.setBearerAuth(accessToken);
                        h.setAccept(List.of(MediaType.APPLICATION_JSON));
                        h.setContentType(MediaType.APPLICATION_JSON);
                    })
                    .body(BodyInserters.fromValue(body))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            return objectMapper.readTree(response);
        } catch (WebClientResponseException e) {
            throw brokerHttp("UPSTOX_HTTP", e);
        } catch (Exception e) {
            throw new BrokerException("UPSTOX_NETWORK", e.getMessage(), e);
        }
    }

    private BrokerException brokerHttp(String code, WebClientResponseException e) {
        String body = e.getResponseBodyAsString(StandardCharsets.UTF_8);
        return new BrokerException(code, "Upstox HTTP " + e.getStatusCode().value() + ": " + body, e);
    }

    private static void throwIfError(JsonNode root) {
        if (root == null) {
            throw new BrokerException("UPSTOX_EMPTY", "Empty Upstox response");
        }
        String status = root.path("status").asText("");
        if ("error".equalsIgnoreCase(status)) {
            String msg = root.path("message").asText(root.toString());
            throw new BrokerException("UPSTOX_ERROR", msg);
        }
    }

    private NormalizedOrder mapOrder(JsonNode o) {
        return new NormalizedOrder(
                text(o, "order_id"),
                text(o, "instrument_token"),
                text(o, "trading_symbol"),
                parseSide(text(o, "transaction_type")),
                text(o, "status"),
                parseOrderType(text(o, "order_type")),
                intOrZero(o, "quantity"),
                intOrZero(o, "filled_quantity"),
                bigDecimal(o, "price"),
                bigDecimal(o, "trigger_price"),
                text(o, "product"),
                parseInstant(text(o, "order_timestamp")),
                o.toString()
        );
    }

    private NormalizedTrade mapTrade(JsonNode t) {
        return new NormalizedTrade(
                text(t, "trade_id"),
                text(t, "order_id"),
                text(t, "instrument_token"),
                text(t, "trading_symbol"),
                parseSide(text(t, "transaction_type")),
                intOrZero(t, "quantity"),
                bigDecimal(t, "price"),
                parseInstant(text(t, "trade_timestamp")),
                t.toString()
        );
    }

    private static OrderSide parseSide(String s) {
        if (s == null) {
            return OrderSide.BUY;
        }
        return s.equalsIgnoreCase("SELL") ? OrderSide.SELL : OrderSide.BUY;
    }

    private static NormalizedOrderType parseOrderType(String s) {
        if (s == null) {
            return NormalizedOrderType.MARKET;
        }
        return switch (s.toUpperCase(Locale.ROOT)) {
            case "LIMIT" -> NormalizedOrderType.LIMIT;
            case "SL" -> NormalizedOrderType.SL;
            case "SL-M", "SL_M" -> NormalizedOrderType.SL_M;
            default -> NormalizedOrderType.MARKET;
        };
    }

    private static Instant parseInstant(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return Instant.parse(s);
        } catch (Exception e) {
            return null;
        }
    }

    private static String text(JsonNode n, String field) {
        if (n == null || !n.has(field) || n.get(field).isNull()) {
            return null;
        }
        String v = n.get(field).asText();
        return v.isBlank() ? null : v;
    }

    private static String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) {
            return a;
        }
        return b;
    }

    private static int intOrZero(JsonNode n, String field) {
        if (n == null || !n.has(field) || n.get(field).isNull()) {
            return 0;
        }
        return n.get(field).asInt(0);
    }

    private static BigDecimal bigDecimal(JsonNode n, String field) {
        if (n == null || !n.has(field) || n.get(field).isNull()) {
            return null;
        }
        if (n.get(field).isNumber()) {
            return n.get(field).decimalValue();
        }
        String s = n.get(field).asText();
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(s);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Map API keys like {@code NSE_EQ:INE123} to canonical pipe form {@code NSE_EQ|INE123}.
     */
    private static String normalizeInstrumentKey(String k) {
        return k.replace(':', '|');
    }
}
