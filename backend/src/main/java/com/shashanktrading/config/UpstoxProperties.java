package com.shashanktrading.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.upstox")
public record UpstoxProperties(
        String clientId,
        String clientSecret,
        String redirectUri,
        String authBaseUrl,
        String apiBaseUrl,
        String orderBaseUrl,
        String instrumentsCsvUrl
) {
}
