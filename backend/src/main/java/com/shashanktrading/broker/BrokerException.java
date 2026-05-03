package com.shashanktrading.broker;

public class BrokerException extends RuntimeException {

    private final String code;

    public BrokerException(String code, String message) {
        super(message);
        this.code = code;
    }

    public BrokerException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
