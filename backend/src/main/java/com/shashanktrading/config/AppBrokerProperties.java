package com.shashanktrading.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.broker")
public record AppBrokerProperties(String defaultVendor) {
}
