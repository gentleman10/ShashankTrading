package com.shashanktrading.account;

import com.shashanktrading.broker.BrokerException;
import com.shashanktrading.broker.BrokerVendorId;
import com.shashanktrading.security.TokenEncryptor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
public class BrokerAccountService {

    private static final String DEFAULT_LABEL = "default";

    private final BrokerAccountRepository repository;
    private final TokenEncryptor tokenEncryptor;

    public BrokerAccountService(BrokerAccountRepository repository, TokenEncryptor tokenEncryptor) {
        this.repository = repository;
        this.tokenEncryptor = tokenEncryptor;
    }

    @Transactional(readOnly = true)
    public String requireAccessToken(BrokerVendorId vendor) {
        return findAccessToken(vendor)
                .orElseThrow(() -> new BrokerException("TOKEN_MISSING", "No stored access token for " + vendor
                        + ". Complete OAuth flow first."));
    }

    @Transactional(readOnly = true)
    public Optional<String> findAccessToken(BrokerVendorId vendor) {
        return repository.findByVendorAndUserLabel(vendor, DEFAULT_LABEL).map(a -> tokenEncryptor.decrypt(a.getAccessTokenEnc()));
    }

    @Transactional
    public void upsertUpstoxTokens(String accessToken, String refreshToken, Integer expiresInSeconds) {
        BrokerAccount acc = repository.findByVendorAndUserLabel(BrokerVendorId.UPSTOX, DEFAULT_LABEL)
                .orElseGet(BrokerAccount::new);
        acc.setVendor(BrokerVendorId.UPSTOX);
        acc.setUserLabel(DEFAULT_LABEL);
        acc.setAccessTokenEnc(tokenEncryptor.encrypt(accessToken));
        if (refreshToken != null && !refreshToken.isBlank()) {
            acc.setRefreshTokenEnc(tokenEncryptor.encrypt(refreshToken));
        }
        if (expiresInSeconds != null && expiresInSeconds > 0) {
            acc.setTokenExpiresAt(Instant.now().plus(expiresInSeconds, ChronoUnit.SECONDS));
        }
        repository.save(acc);
    }
}
