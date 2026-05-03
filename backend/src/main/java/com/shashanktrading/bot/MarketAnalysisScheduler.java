package com.shashanktrading.bot;

import com.shashanktrading.config.BotProperties;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Component
public class MarketAnalysisScheduler {

    private final BotProperties botProperties;
    private final BotOrchestrationService botOrchestrationService;

    public MarketAnalysisScheduler(BotProperties botProperties, BotOrchestrationService botOrchestrationService) {
        this.botProperties = botProperties;
        this.botOrchestrationService = botOrchestrationService;
    }

    @Scheduled(cron = "${app.bot.cron}", zone = "${app.bot.timezone}")
    public void scheduledRun() {
        if (!botProperties.schedulerEnabled()) {
            return;
        }
        ZoneId zone = ZoneId.of(botProperties.timezone());
        ZonedDateTime now = ZonedDateTime.now(zone);
        DayOfWeek d = now.getDayOfWeek();
        if (d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY) {
            return;
        }
        LocalTime t = now.toLocalTime();
        LocalTime open = LocalTime.of(botProperties.marketOpenHour(), botProperties.marketOpenMinute());
        LocalTime close = LocalTime.of(botProperties.marketCloseHour(), botProperties.marketCloseMinute());
        if (t.isBefore(open) || !t.isBefore(close)) {
            return;
        }
        botOrchestrationService.runAnalysis();
    }
}
