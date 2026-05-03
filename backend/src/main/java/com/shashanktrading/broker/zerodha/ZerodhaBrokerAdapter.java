package com.shashanktrading.broker.zerodha;

import com.shashanktrading.broker.BrokerException;
import com.shashanktrading.broker.BrokerTradingGateway;
import com.shashanktrading.broker.BrokerVendorId;
import com.shashanktrading.broker.dto.*;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Skeleton for Zerodha Kite Connect. Next steps: create an app at https://developers.kite.trade/ , implement the OAuth
 * redirect and token exchange, then map orders/portfolio/trades to {@link com.shashanktrading.broker.BrokerTradingGateway}. Keep
 * {@code app.broker.default-vendor} as UPSTOX until this class is complete.
 */
@Component
public class ZerodhaBrokerAdapter implements BrokerTradingGateway {

    private static final String MSG =
            "Zerodha (Kite Connect) adapter is not implemented yet. Use UPSTOX or implement OAuth + REST mapping in ZerodhaBrokerAdapter.";

    @Override
    public BrokerVendorId vendorId() {
        return BrokerVendorId.ZERODHA;
    }

    @Override
    public PlaceOrderResult placeOrder(String accessToken, PlaceOrderCommand command) {
        throw new BrokerException("NOT_IMPLEMENTED", MSG);
    }

    @Override
    public List<NormalizedOrder> listOrders(String accessToken, OrderQuery query) {
        throw new BrokerException("NOT_IMPLEMENTED", MSG);
    }

    @Override
    public List<NormalizedTrade> listTrades(String accessToken, TradeQuery query) {
        throw new BrokerException("NOT_IMPLEMENTED", MSG);
    }

    @Override
    public PortfolioSnapshot getPortfolio(String accessToken) {
        throw new BrokerException("NOT_IMPLEMENTED", MSG);
    }

    @Override
    public Map<String, LtpQuote> getLtpQuotes(String accessToken, Collection<String> instrumentKeys) {
        throw new BrokerException("NOT_IMPLEMENTED", MSG);
    }
}
