package com.shashanktrading.bot;

import com.shashanktrading.config.BotProperties;
import com.shashanktrading.trading.BrokerTradingFacade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BotOrchestrationService {

    private static final Logger log = LoggerFactory.getLogger(BotOrchestrationService.class);

    private final BrokerTradingFacade brokerTradingFacade;
    private final BotProperties botProperties;
    private final MarketAnalyzer marketAnalyzer;
    private final TradeProposalRepository tradeProposalRepository;
    private final ProposalAuditRepository proposalAuditRepository;

    public BotOrchestrationService(
            BrokerTradingFacade brokerTradingFacade,
            BotProperties botProperties,
            MarketAnalyzer marketAnalyzer,
            TradeProposalRepository tradeProposalRepository,
            ProposalAuditRepository proposalAuditRepository) {
        this.brokerTradingFacade = brokerTradingFacade;
        this.botProperties = botProperties;
        this.marketAnalyzer = marketAnalyzer;
        this.tradeProposalRepository = tradeProposalRepository;
        this.proposalAuditRepository = proposalAuditRepository;
    }

    @Transactional
    public int runAnalysis() {
        var vendor = brokerTradingFacade.defaultVendor();
        List<String> keys = parseInstrumentKeys(botProperties.watchInstrumentKeys());
        if (keys.isEmpty()) {
            log.info("Bot analysis skipped: app.bot.watch-instrument-keys is empty");
            return 0;
        }

        var quotes = brokerTradingFacade.ltpQuotes(vendor, keys);
        List<TradeProposalDraft> drafts = marketAnalyzer.propose(vendor, quotes, botProperties);

        int saved = 0;
        for (TradeProposalDraft d : drafts) {
            if (tradeProposalRepository.existsByInstrumentTokenAndStatus(d.instrumentToken(), ProposalStatus.PENDING)) {
                continue;
            }
            TradeProposal entity = fromDraft(d);
            entity = tradeProposalRepository.save(entity);
            audit(entity.getId(), "CREATED", d.rationale());
            saved++;
        }
        return saved;
    }

    private TradeProposal fromDraft(TradeProposalDraft d) {
        TradeProposal p = new TradeProposal();
        p.setVendor(d.vendor());
        p.setInstrumentToken(d.instrumentToken());
        p.setTradingSymbol(d.tradingSymbol());
        p.setSide(d.side());
        p.setQuantity(d.quantity());
        p.setProduct(d.product());
        p.setOrderType(d.orderType());
        p.setLimitPrice(d.limitPrice());
        p.setRationale(d.rationale());
        p.setConfidence(d.confidence());
        p.setStatus(ProposalStatus.PENDING);
        p.setExpiresAt(d.expiresAt());
        p.setCreatedAt(Instant.now());
        return p;
    }

    private void audit(Long proposalId, String action, String detail) {
        ProposalAudit a = new ProposalAudit();
        a.setProposalId(proposalId);
        a.setAction(action);
        a.setDetail(detail);
        proposalAuditRepository.save(a);
    }

    private static List<String> parseInstrumentKeys(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
