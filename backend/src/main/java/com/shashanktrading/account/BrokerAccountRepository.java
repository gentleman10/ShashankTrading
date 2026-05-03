package com.shashanktrading.account;

import com.shashanktrading.broker.BrokerVendorId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BrokerAccountRepository extends JpaRepository<BrokerAccount, Long> {

    Optional<BrokerAccount> findByVendorAndUserLabel(BrokerVendorId vendor, String userLabel);
}
