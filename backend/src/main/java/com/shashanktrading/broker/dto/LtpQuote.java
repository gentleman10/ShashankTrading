package com.shashanktrading.broker.dto;

import java.math.BigDecimal;

public record LtpQuote(
        String instrumentToken,
        BigDecimal lastPrice,
        BigDecimal previousClose,
        long volume,
        long lastTradedQty
) {
}
