package com.shashanktrading.api;

import com.shashanktrading.broker.BrokerException;
import com.shashanktrading.broker.BrokerVendorId;
import com.shashanktrading.trading.BrokerTradingFacade;

public final class VendorHeader {

    public static final String NAME = "X-Broker-Vendor";

    private VendorHeader() {}

    public static BrokerVendorId resolve(String headerValue, BrokerTradingFacade facade) {
        if (headerValue == null || headerValue.isBlank()) {
            return facade.defaultVendor();
        }
        try {
            return BrokerVendorId.valueOf(headerValue.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BrokerException("INVALID_VENDOR", "Unknown broker vendor: " + headerValue);
        }
    }
}
