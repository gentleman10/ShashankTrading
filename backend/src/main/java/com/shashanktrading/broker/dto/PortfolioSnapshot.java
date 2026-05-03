package com.shashanktrading.broker.dto;

import java.util.List;

public record PortfolioSnapshot(List<PositionRow> positions) {
}
