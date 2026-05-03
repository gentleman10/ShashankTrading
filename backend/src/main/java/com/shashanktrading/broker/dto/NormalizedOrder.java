package com.shashanktrading.broker.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record NormalizedOrder(
        String vendorOrderId,
        String instrumentToken,
        String tradingSymbol,
        OrderSide side,
        String status,
        NormalizedOrderType orderType,
        int quantity,
        int filledQuantity,
        BigDecimal price,
        BigDecimal triggerPrice,
        String product,
        Instant orderTimestamp,
        String rawVendorPayload
) {
}
