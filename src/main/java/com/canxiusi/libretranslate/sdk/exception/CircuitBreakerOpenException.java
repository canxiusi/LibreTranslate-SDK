package com.canxiusi.libretranslate.sdk.exception;

/**
 * 熔断器打开时抛出的异常
 */
public class CircuitBreakerOpenException extends LibreTranslateException {

    public CircuitBreakerOpenException(String message) {
        super(message);
    }

    public CircuitBreakerOpenException(String message, Throwable cause) {
        super(message, cause);
    }
}
