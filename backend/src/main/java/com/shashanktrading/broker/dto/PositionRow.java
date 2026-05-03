package com.shashanktrading.broker.dto;

import java.math.BigDecimal;

public record PositionRow(
        String instrumentToken,
        String tradingSymbol,
        String exchange,
        String product,
        int quantity,
        BigDecimal averagePrice,
        BigDecimal lastPrice,
        BigDecimal pnl,
        BigDecimal unrealised,
        BigDecimal realised
) {
}
