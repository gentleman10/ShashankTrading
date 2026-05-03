package com.shashanktrading.broker.dto;

import java.time.Instant;

public record OrderQuery(String status, Instant from, Instant to, Integer pageSize) {
}
