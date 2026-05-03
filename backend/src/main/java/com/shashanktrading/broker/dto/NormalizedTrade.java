package com.shashanktrading.broker.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record NormalizedTrade(
        String tradeId,
        String vendorOrderId,
        String instrumentToken,
        String tradingSymbol,
        OrderSide side,
        int quantity,
        BigDecimal price,
        Instant tradeTime,
        String rawVendorPayload
) {
}
