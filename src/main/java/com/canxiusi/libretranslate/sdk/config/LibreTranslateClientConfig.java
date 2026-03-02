package com.canxiusi.libretranslate.sdk.config;

import com.canxiusi.libretranslate.sdk.fallback.TranslationFallback;

import java.time.Duration;

/**
 * <pre>
 * SDK 客户端配置对象。
 * </pre>
 */
public class LibreTranslateClientConfig {

    private String baseUrl;
    private Duration connectTimeout;
    private Duration readTimeout;
    private Integer maxRetries;
    private Duration retryBackoff;
    private String apiKey;
    private Boolean retryEnabled;
    private Integer circuitFailureThreshold;
    private Duration circuitOpenDuration;
    private Integer circuitHalfOpenSuccessThreshold;
    private Boolean fallbackEnabled;
    private TranslationFallback translationFallback;
    private Integer corePoolSize;
    private Integer maxPoolSize;
    private Integer queueCapacity;
    private Duration keepAliveDuration;
    private Duration closeAwaitDuration;
    private Integer okhttpMaxIdleConnections;
    private Duration okhttpConnectionKeepAliveDuration;

    public LibreTranslateClientConfig() {
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public Duration getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(Duration connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public Duration getReadTimeout() {
        return readTimeout;
    }

    public void setReadTimeout(Duration readTimeout) {
        this.readTimeout = readTimeout;
    }

    public Integer getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(Integer maxRetries) {
        this.maxRetries = maxRetries;
    }

    public Duration getRetryBackoff() {
        return retryBackoff;
    }

    public void setRetryBackoff(Duration retryBackoff) {
        this.retryBackoff = retryBackoff;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public Boolean getRetryEnabled() {
        return retryEnabled;
    }

    public void setRetryEnabled(Boolean retryEnabled) {
        this.retryEnabled = retryEnabled;
    }

    public Integer getCircuitFailureThreshold() {
        return circuitFailureThreshold;
    }

    public void setCircuitFailureThreshold(Integer circuitFailureThreshold) {
        this.circuitFailureThreshold = circuitFailureThreshold;
    }

    public Duration getCircuitOpenDuration() {
        return circuitOpenDuration;
    }

    public void setCircuitOpenDuration(Duration circuitOpenDuration) {
        this.circuitOpenDuration = circuitOpenDuration;
    }

    public Integer getCircuitHalfOpenSuccessThreshold() {
        return circuitHalfOpenSuccessThreshold;
    }

    public void setCircuitHalfOpenSuccessThreshold(Integer circuitHalfOpenSuccessThreshold) {
        this.circuitHalfOpenSuccessThreshold = circuitHalfOpenSuccessThreshold;
    }

    public Boolean getFallbackEnabled() {
        return fallbackEnabled;
    }

    public void setFallbackEnabled(Boolean fallbackEnabled) {
        this.fallbackEnabled = fallbackEnabled;
    }

    public TranslationFallback getTranslationFallback() {
        return translationFallback;
    }

    public void setTranslationFallback(TranslationFallback translationFallback) {
        this.translationFallback = translationFallback;
    }

    public Integer getCorePoolSize() {
        return corePoolSize;
    }

    public void setCorePoolSize(Integer corePoolSize) {
        this.corePoolSize = corePoolSize;
    }

    public Integer getMaxPoolSize() {
        return maxPoolSize;
    }

    public void setMaxPoolSize(Integer maxPoolSize) {
        this.maxPoolSize = maxPoolSize;
    }

    public Integer getQueueCapacity() {
        return queueCapacity;
    }

    public void setQueueCapacity(Integer queueCapacity) {
        this.queueCapacity = queueCapacity;
    }

    public Duration getKeepAliveDuration() {
        return keepAliveDuration;
    }

    public void setKeepAliveDuration(Duration keepAliveDuration) {
        this.keepAliveDuration = keepAliveDuration;
    }

    public Duration getCloseAwaitDuration() {
        return closeAwaitDuration;
    }

    public void setCloseAwaitDuration(Duration closeAwaitDuration) {
        this.closeAwaitDuration = closeAwaitDuration;
    }

    public Integer getOkhttpMaxIdleConnections() {
        return okhttpMaxIdleConnections;
    }

    public void setOkhttpMaxIdleConnections(Integer okhttpMaxIdleConnections) {
        this.okhttpMaxIdleConnections = okhttpMaxIdleConnections;
    }

    public Duration getOkhttpConnectionKeepAliveDuration() {
        return okhttpConnectionKeepAliveDuration;
    }

    public void setOkhttpConnectionKeepAliveDuration(Duration okhttpConnectionKeepAliveDuration) {
        this.okhttpConnectionKeepAliveDuration = okhttpConnectionKeepAliveDuration;
    }

    @Override
    public String toString() {
        return "LibreTranslateClientConfig{" +
            "baseUrl='" + baseUrl + '\'' +
            ", connectTimeout=" + connectTimeout +
            ", readTimeout=" + readTimeout +
            ", maxRetries=" + maxRetries +
            ", retryBackoff=" + retryBackoff +
            ", apiKey='" + (apiKey == null ? "null" : "***") + '\'' +
            ", retryEnabled=" + retryEnabled +
            ", circuitFailureThreshold=" + circuitFailureThreshold +
            ", circuitOpenDuration=" + circuitOpenDuration +
            ", circuitHalfOpenSuccessThreshold=" + circuitHalfOpenSuccessThreshold +
            ", fallbackEnabled=" + fallbackEnabled +
            ", translationFallback=" + (translationFallback == null ? "null" : translationFallback.getClass().getSimpleName()) +
            ", corePoolSize=" + corePoolSize +
            ", maxPoolSize=" + maxPoolSize +
            ", queueCapacity=" + queueCapacity +
            ", keepAliveDuration=" + keepAliveDuration +
            ", closeAwaitDuration=" + closeAwaitDuration +
            ", okhttpMaxIdleConnections=" + okhttpMaxIdleConnections +
            ", okhttpConnectionKeepAliveDuration=" + okhttpConnectionKeepAliveDuration +
            '}';
    }
}
