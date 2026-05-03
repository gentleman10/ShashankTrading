package com.shashanktrading.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "app.bot")
public record BotProperties(
        boolean schedulerEnabled,
        String cron,
        String timezone,
        int marketOpenHour,
        int marketOpenMinute,
        int marketCloseHour,
        int marketCloseMinute,
        String watchInstrumentKeys,
        BigDecimal minVolumeRatio,
        BigDecimal momentumThresholdPercent,
        int defaultProposalQuantity
) {
}
