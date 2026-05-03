package com.shashanktrading.bot;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProposalAuditRepository extends JpaRepository<ProposalAudit, Long> {
}
