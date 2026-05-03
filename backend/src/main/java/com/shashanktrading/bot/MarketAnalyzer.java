package com.shashanktrading.bot;

import com.shashanktrading.broker.BrokerVendorId;
import com.shashanktrading.broker.dto.LtpQuote;
import com.shashanktrading.config.BotProperties;

import java.util.List;
import java.util.Map;

public interface MarketAnalyzer {

    List<TradeProposalDraft> propose(
            BrokerVendorId vendor, Map<String, LtpQuote> quotesByInstrumentKey, BotProperties botProperties);
}
