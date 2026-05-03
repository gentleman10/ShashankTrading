package com.shashanktrading.api;

import com.shashanktrading.bot.BotOrchestrationService;
import com.shashanktrading.bot.ProposalStatus;
import com.shashanktrading.bot.TradeProposal;
import com.shashanktrading.bot.TradeProposalLifecycleService;
import com.shashanktrading.bot.TradeProposalRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/bot")
public class BotController {

    private final BotOrchestrationService botOrchestrationService;
    private final TradeProposalLifecycleService tradeProposalLifecycleService;
    private final TradeProposalRepository tradeProposalRepository;

    public BotController(
            BotOrchestrationService botOrchestrationService,
            TradeProposalLifecycleService tradeProposalLifecycleService,
            TradeProposalRepository tradeProposalRepository) {
        this.botOrchestrationService = botOrchestrationService;
        this.tradeProposalLifecycleService = tradeProposalLifecycleService;
        this.tradeProposalRepository = tradeProposalRepository;
    }

    @PostMapping("/run-analysis")
    public Map<String, Object> runAnalysis() {
        int n = botOrchestrationService.runAnalysis();
        return Map.of("proposalsCreated", n);
    }

    @GetMapping("/proposals")
    public List<ProposalResponse> proposals(
            @RequestParam(required = false) ProposalStatus status, @RequestParam(defaultValue = "100") int limit) {
        int capped = Math.min(Math.max(limit, 1), 500);
        var page = PageRequest.of(0, capped);
        List<TradeProposal> rows =
                status == null ? tradeProposalRepository.findAllByOrderByCreatedAtDesc(page)
                        : tradeProposalRepository.findByStatusOrderByCreatedAtDesc(status, page);
        return rows.stream().map(ProposalResponse::from).toList();
    }

    @PostMapping("/proposals/{id}/approve")
    public ProposalResponse approve(@PathVariable long id) {
        TradeProposal p = tradeProposalLifecycleService.approve(id);
        return ProposalResponse.from(p);
    }

    @PostMapping("/proposals/{id}/reject")
    public ProposalResponse reject(@PathVariable long id) {
        TradeProposal p = tradeProposalLifecycleService.reject(id);
        return ProposalResponse.from(p);
    }
}
