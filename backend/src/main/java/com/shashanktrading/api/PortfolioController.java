package com.shashanktrading.api;

import com.shashanktrading.broker.dto.PortfolioSnapshot;
import com.shashanktrading.trading.BrokerTradingFacade;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/portfolio")
public class PortfolioController {

    private final BrokerTradingFacade brokerTradingFacade;

    public PortfolioController(BrokerTradingFacade brokerTradingFacade) {
        this.brokerTradingFacade = brokerTradingFacade;
    }

    @GetMapping
    public PortfolioSnapshot portfolio(@RequestHeader(value = VendorHeader.NAME, required = false) String vendorHeader) {
        var vendor = VendorHeader.resolve(vendorHeader, brokerTradingFacade);
        return brokerTradingFacade.portfolio(vendor);
    }
}
