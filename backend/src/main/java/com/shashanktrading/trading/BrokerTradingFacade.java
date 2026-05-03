package com.shashanktrading.trading;

import com.shashanktrading.account.BrokerAccountService;
import com.shashanktrading.broker.BrokerException;
import com.shashanktrading.broker.BrokerRouter;
import com.shashanktrading.broker.BrokerVendorId;
import com.shashanktrading.broker.dto.*;
import com.shashanktrading.instruments.InstrumentCatalogService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class BrokerTradingFacade {

    private final BrokerRouter brokerRouter;
    private final BrokerAccountService brokerAccountService;
    private final InstrumentCatalogService instrumentCatalogService;

    public BrokerTradingFacade(
            BrokerRouter brokerRouter,
            BrokerAccountService brokerAccountService,
            InstrumentCatalogService instrumentCatalogService) {
        this.brokerRouter = brokerRouter;
        this.brokerAccountService = brokerAccountService;
        this.instrumentCatalogService = instrumentCatalogService;
    }

    public PlaceOrderResult placeOrder(BrokerVendorId vendor, PlaceOrderCommand command) {
        String token = brokerAccountService.requireAccessToken(vendor);
        return brokerRouter.gateway(vendor).placeOrder(token, command);
    }

    /**
     * Resolves {@link PlaceOrderCommand#instrumentToken()} from NSE equity symbol when missing.
     */
    public PlaceOrderResult placeOrderWithResolution(BrokerVendorId vendor, PlaceOrderCommand draftCommand, Optional<String> tradingSymbolHint) {
        String ik = draftCommand.instrumentToken();
        if (ik == null || ik.isBlank()) {
            String sym =
                    tradingSymbolHint.orElseThrow(() -> new BrokerException("VALIDATION", "instrument_token or trading_symbol required"));
            ik = instrumentCatalogService
                    .resolveNseEquitySymbol(sym)
                    .orElseThrow(() -> new BrokerException(
                            "INSTRUMENT",
                            "Unknown NSE equity symbol or catalog not loaded: " + sym + ". Pass instrument_token or reload instruments."));
        }
        var resolved = new PlaceOrderCommand(
                ik.trim(),
                draftCommand.side(),
                draftCommand.quantity(),
                draftCommand.product(),
                draftCommand.orderType(),
                draftCommand.limitPrice(),
                draftCommand.triggerPrice(),
                draftCommand.amo(),
                draftCommand.tag());
        return placeOrder(vendor, resolved);
    }

    public List<NormalizedOrder> listOrders(BrokerVendorId vendor, OrderQuery query) {
        String token = brokerAccountService.requireAccessToken(vendor);
        return brokerRouter.gateway(vendor).listOrders(token, query);
    }

    public List<NormalizedTrade> listTrades(BrokerVendorId vendor, TradeQuery query) {
        String token = brokerAccountService.requireAccessToken(vendor);
        return brokerRouter.gateway(vendor).listTrades(token, query);
    }

    public PortfolioSnapshot portfolio(BrokerVendorId vendor) {
        String token = brokerAccountService.requireAccessToken(vendor);
        return brokerRouter.gateway(vendor).getPortfolio(token);
    }

    public Map<String, LtpQuote> ltpQuotes(BrokerVendorId vendor, Collection<String> instrumentKeys) {
        String token = brokerAccountService.requireAccessToken(vendor);
        return brokerRouter.gateway(vendor).getLtpQuotes(token, instrumentKeys);
    }

    public BrokerVendorId defaultVendor() {
        return brokerRouter.defaultVendor();
    }

    public Optional<String> resolveNseSymbol(String symbol) {
        return instrumentCatalogService.resolveNseEquitySymbol(symbol);
    }
}
