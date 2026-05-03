package com.shashanktrading.api;

import com.shashanktrading.broker.dto.*;
import com.shashanktrading.trading.BrokerTradingFacade;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1")
public class OrdersController {

    private final BrokerTradingFacade brokerTradingFacade;

    public OrdersController(BrokerTradingFacade brokerTradingFacade) {
        this.brokerTradingFacade = brokerTradingFacade;
    }

    @PostMapping("/orders")
    public PlaceOrderResult place(
            @RequestHeader(value = VendorHeader.NAME, required = false) String vendorHeader,
            @Valid @RequestBody PlaceOrderRequest body) {
        var vendor = VendorHeader.resolve(vendorHeader, brokerTradingFacade);
        var cmd = new PlaceOrderCommand(
                body.instrumentToken(),
                body.side(),
                body.quantity(),
                body.product(),
                body.orderType(),
                body.limitPrice(),
                body.triggerPrice(),
                body.amo() != null && body.amo(),
                body.tag());
        return brokerTradingFacade.placeOrderWithResolution(vendor, cmd, Optional.ofNullable(body.tradingSymbol()));
    }

    @GetMapping("/orders")
    public List<NormalizedOrder> orders(
            @RequestHeader(value = VendorHeader.NAME, required = false) String vendorHeader,
            @RequestParam(required = false) String status) {
        var vendor = VendorHeader.resolve(vendorHeader, brokerTradingFacade);
        return brokerTradingFacade.listOrders(vendor, new OrderQuery(status, null, null, null));
    }

    @GetMapping("/trades")
    public List<NormalizedTrade> trades(@RequestHeader(value = VendorHeader.NAME, required = false) String vendorHeader) {
        var vendor = VendorHeader.resolve(vendorHeader, brokerTradingFacade);
        return brokerTradingFacade.listTrades(vendor, new TradeQuery(null, null, null));
    }
}
