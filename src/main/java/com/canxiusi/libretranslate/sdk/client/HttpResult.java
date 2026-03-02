package com.canxiusi.libretranslate.sdk.client;

/**
 * <pre>
 * HTTP 响应结果对象。
 * </pre>
 */
public class HttpResult {

    private final Integer statusCode;
    private final String body;

    public HttpResult(Integer statusCode, String body) {
        this.statusCode = statusCode;
        this.body = body;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public String getBody() {
        return body;
    }
}
