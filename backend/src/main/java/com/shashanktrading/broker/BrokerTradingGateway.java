package com.shashanktrading.broker;

import com.shashanktrading.broker.dto.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface BrokerTradingGateway {

    BrokerVendorId vendorId();

    PlaceOrderResult placeOrder(String accessToken, PlaceOrderCommand command);

    List<NormalizedOrder> listOrders(String accessToken, OrderQuery query);

    List<NormalizedTrade> listTrades(String accessToken, TradeQuery query);

    PortfolioSnapshot getPortfolio(String accessToken);

    Map<String, LtpQuote> getLtpQuotes(String accessToken, Collection<String> instrumentKeys);
}
