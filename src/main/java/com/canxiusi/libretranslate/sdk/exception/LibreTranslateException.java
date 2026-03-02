package com.canxiusi.libretranslate.sdk.exception;

/**
 * <pre>
 * SDK 基础异常。
 * </pre>
 */
public class LibreTranslateException extends Exception {

    public LibreTranslateException(String message) {
        super(message);
    }

    public LibreTranslateException(String message, Throwable cause) {
        super(message, cause);
    }
}
