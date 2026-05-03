package com.shashanktrading.broker.dto;

import java.time.Instant;

public record TradeQuery(Instant from, Instant to, Integer pageSize) {
}
