package com.shashanktrading.api;

import com.shashanktrading.bot.ProposalStatus;
import com.shashanktrading.bot.TradeProposal;
import com.shashanktrading.broker.BrokerVendorId;

import java.math.BigDecimal;
import java.time.Instant;

public record ProposalResponse(
        long id,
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
        ProposalStatus status,
        Instant expiresAt,
        Instant createdAt,
        String vendorOrderId,
        String executionError,
        Instant executedAt) {

    public static ProposalResponse from(TradeProposal p) {
        return new ProposalResponse(
                p.getId(),
                p.getVendor(),
                p.getInstrumentToken(),
                p.getTradingSymbol(),
                p.getSide(),
                p.getQuantity(),
                p.getProduct(),
                p.getOrderType(),
                p.getLimitPrice(),
                p.getRationale(),
                p.getConfidence(),
                p.getStatus(),
                p.getExpiresAt(),
                p.getCreatedAt(),
                p.getVendorOrderId(),
                p.getExecutionError(),
                p.getExecutedAt());
    }
}
