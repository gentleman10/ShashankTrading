package com.shashanktrading.bot;

import com.shashanktrading.broker.BrokerException;
import com.shashanktrading.broker.dto.*;
import com.shashanktrading.trading.BrokerTradingFacade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@Service
public class TradeProposalLifecycleService {

    private final TradeProposalRepository tradeProposalRepository;
    private final ProposalAuditRepository proposalAuditRepository;
    private final BrokerTradingFacade brokerTradingFacade;

    public TradeProposalLifecycleService(
            TradeProposalRepository tradeProposalRepository,
            ProposalAuditRepository proposalAuditRepository,
            BrokerTradingFacade brokerTradingFacade) {
        this.tradeProposalRepository = tradeProposalRepository;
        this.proposalAuditRepository = proposalAuditRepository;
        this.brokerTradingFacade = brokerTradingFacade;
    }

    @Transactional
    public TradeProposal approve(long proposalId) {
        TradeProposal p = tradeProposalRepository
                .findById(proposalId)
                .orElseThrow(() -> new BrokerException("NOT_FOUND", "Proposal not found: " + proposalId));
        if (p.getStatus() != ProposalStatus.PENDING) {
            throw new BrokerException("INVALID_STATE", "Proposal is not pending: " + p.getStatus());
        }
        if (Instant.now().isAfter(p.getExpiresAt())) {
            p.setStatus(ProposalStatus.EXPIRED);
            tradeProposalRepository.save(p);
            audit(p.getId(), "EXPIRED", "Expired before approval");
            throw new BrokerException("EXPIRED", "Proposal expired");
        }

        PlaceOrderCommand cmd = new PlaceOrderCommand(
                p.getInstrumentToken(),
                OrderSide.valueOf(p.getSide()),
                p.getQuantity(),
                "I".equalsIgnoreCase(p.getProduct()) ? ProductType.INTRADAY : ProductType.DELIVERY,
                parseOrderType(p.getOrderType()),
                p.getLimitPrice(),
                null,
                false,
                "proposal-" + p.getId());

        audit(p.getId(), "APPROVED", "Submitting order to broker");
        try {
            PlaceOrderResult result = brokerTradingFacade.placeOrder(p.getVendor(), cmd);
            p.setStatus(ProposalStatus.EXECUTED);
            p.setVendorOrderId(result.vendorOrderId());
            p.setExecutedAt(Instant.now());
            p.setExecutionError(null);
            tradeProposalRepository.save(p);
            audit(p.getId(), "EXECUTED", "Order id " + p.getVendorOrderId());
            return p;
        } catch (BrokerException e) {
            p.setStatus(ProposalStatus.FAILED);
            p.setExecutionError(e.getMessage());
            tradeProposalRepository.save(p);
            audit(p.getId(), "FAILED", e.getMessage());
            throw e;
        } catch (Exception e) {
            p.setStatus(ProposalStatus.FAILED);
            p.setExecutionError(e.getMessage());
            tradeProposalRepository.save(p);
            audit(p.getId(), "FAILED", e.getMessage());
            throw new BrokerException("EXECUTION", e.getMessage(), e);
        }
    }

    private static NormalizedOrderType parseOrderType(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new BrokerException("CONFIG", "Proposal missing order type");
        }
        String s = raw.trim().toUpperCase(Locale.ROOT);
        if ("SL-M".equals(s) || "SL_M".equals(s)) {
            return NormalizedOrderType.SL_M;
        }
        return NormalizedOrderType.valueOf(s.replace('-', '_'));
    }

    @Transactional
    public TradeProposal reject(long proposalId) {
        TradeProposal p = tradeProposalRepository
                .findById(proposalId)
                .orElseThrow(() -> new BrokerException("NOT_FOUND", "Proposal not found: " + proposalId));
        if (p.getStatus() != ProposalStatus.PENDING) {
            throw new BrokerException("INVALID_STATE", "Proposal is not pending: " + p.getStatus());
        }
        p.setStatus(ProposalStatus.REJECTED);
        tradeProposalRepository.save(p);
        audit(p.getId(), "REJECTED", "User rejected");
        return p;
    }

    private void audit(Long proposalId, String action, String detail) {
        ProposalAudit a = new ProposalAudit();
        a.setProposalId(proposalId);
        a.setAction(action);
        a.setDetail(detail);
        proposalAuditRepository.save(a);
    }
}
