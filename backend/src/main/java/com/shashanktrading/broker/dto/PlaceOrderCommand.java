package com.shashanktrading.broker.dto;

import java.math.BigDecimal;

public record PlaceOrderCommand(
        String instrumentToken,
        OrderSide side,
        int quantity,
        ProductType product,
        NormalizedOrderType orderType,
        BigDecimal limitPrice,
        BigDecimal triggerPrice,
        boolean amo,
        String tag
) {
}
