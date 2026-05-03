package com.shashanktrading.bot;

import com.shashanktrading.broker.BrokerVendorId;

import java.math.BigDecimal;
import java.time.Instant;

public record TradeProposalDraft(
        BrokerVendorId vendor,
        String instrumentToken,
        String tradingSymbol,
        String side,
        int quantity,
        String product,
        String orderType,
        BigDecimal limitPrice,
        String rationale,
        BigDecimal confidence,
        Instant expiresAt
) {
}
