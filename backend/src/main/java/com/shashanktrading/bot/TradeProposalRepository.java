package com.shashanktrading.bot;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TradeProposalRepository extends JpaRepository<TradeProposal, Long> {

    boolean existsByInstrumentTokenAndStatus(String instrumentToken, ProposalStatus status);

    List<TradeProposal> findByStatusOrderByCreatedAtDesc(ProposalStatus status);

    List<TradeProposal> findAllByOrderByCreatedAtDesc(Pageable page);

    List<TradeProposal> findByStatusOrderByCreatedAtDesc(ProposalStatus status, Pageable page);
}
