package com.shashanktrading.api;

import com.shashanktrading.broker.dto.NormalizedOrderType;
import com.shashanktrading.broker.dto.OrderSide;
import com.shashanktrading.broker.dto.ProductType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PlaceOrderRequest(
        String instrumentToken,
        String tradingSymbol,
        @NotNull OrderSide side,
        @Positive int quantity,
        @NotNull ProductType product,
        @NotNull NormalizedOrderType orderType,
        BigDecimal limitPrice,
        BigDecimal triggerPrice,
        Boolean amo,
        String tag
) {
}
