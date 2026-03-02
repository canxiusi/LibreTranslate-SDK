package com.canxiusi.libretranslate.sdk.exception;

/**
 * <pre>
 * HTTP 调用超时异常。
 * </pre>
 */
public class LibreTranslateTimeoutException extends LibreTranslateException {

    public LibreTranslateTimeoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
