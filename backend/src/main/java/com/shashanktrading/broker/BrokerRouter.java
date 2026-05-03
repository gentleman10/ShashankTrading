package com.shashanktrading.broker;

import com.shashanktrading.config.AppBrokerProperties;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class BrokerRouter {

    private final Map<BrokerVendorId, BrokerTradingGateway> gateways;
    private final AppBrokerProperties brokerProperties;

    public BrokerRouter(List<BrokerTradingGateway> gateways, AppBrokerProperties brokerProperties) {
        this.gateways = gateways.stream()
                .collect(Collectors.toMap(BrokerTradingGateway::vendorId, Function.identity(), (a, b) -> {
                    throw new IllegalStateException("Duplicate gateway for vendor");
                }));
        this.brokerProperties = brokerProperties;
    }

    public BrokerVendorId defaultVendor() {
        try {
            return BrokerVendorId.valueOf(brokerProperties.defaultVendor().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BrokerException(
                    "CONFIG",
                    "Invalid app.broker.default-vendor: " + brokerProperties.defaultVendor());
        }
    }

    public BrokerTradingGateway gateway(BrokerVendorId vendorId) {
        BrokerTradingGateway g = gateways.get(vendorId);
        if (g == null) {
            throw new BrokerException("UNKNOWN_VENDOR", "No gateway registered for " + vendorId);
        }
        return g;
    }

    public BrokerTradingGateway defaultGateway() {
        return gateway(defaultVendor());
    }
}
