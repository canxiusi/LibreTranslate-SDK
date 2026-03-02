package com.canxiusi.libretranslate.sdk.config;

import com.canxiusi.libretranslate.sdk.fallback.OriginalTextFallback;
import com.canxiusi.libretranslate.sdk.fallback.TranslationFallback;

import java.time.Duration;
import java.util.Objects;

/**
 * <pre>
 * SDK 配置构建器，负责参数校验与默认值填充。
 * </pre>
 */
public class LibreTranslateClientConfigBuilder {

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

    public LibreTranslateClientConfigBuilder setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
        return this;
    }

    public LibreTranslateClientConfigBuilder setConnectTimeout(Duration connectTimeout) {
        this.connectTimeout = connectTimeout;
        return this;
    }

    public LibreTranslateClientConfigBuilder setReadTimeout(Duration readTimeout) {
        this.readTimeout = readTimeout;
        return this;
    }

    public LibreTranslateClientConfigBuilder setMaxRetries(Integer maxRetries) {
        this.maxRetries = maxRetries;
        return this;
    }

    public LibreTranslateClientConfigBuilder setRetryBackoff(Duration retryBackoff) {
        this.retryBackoff = retryBackoff;
        return this;
    }

    public LibreTranslateClientConfigBuilder setApiKey(String apiKey) {
        this.apiKey = apiKey;
        return this;
    }

    public LibreTranslateClientConfigBuilder setRetryEnabled(Boolean retryEnabled) {
        this.retryEnabled = retryEnabled;
        return this;
    }

    public LibreTranslateClientConfigBuilder setCircuitFailureThreshold(Integer circuitFailureThreshold) {
        this.circuitFailureThreshold = circuitFailureThreshold;
        return this;
    }

    public LibreTranslateClientConfigBuilder setCircuitOpenDuration(Duration circuitOpenDuration) {
        this.circuitOpenDuration = circuitOpenDuration;
        return this;
    }

    public LibreTranslateClientConfigBuilder setCircuitHalfOpenSuccessThreshold(Integer threshold) {
        this.circuitHalfOpenSuccessThreshold = threshold;
        return this;
    }

    public LibreTranslateClientConfigBuilder setFallbackEnabled(Boolean fallbackEnabled) {
        this.fallbackEnabled = fallbackEnabled;
        return this;
    }

    public LibreTranslateClientConfigBuilder setTranslationFallback(TranslationFallback translationFallback) {
        this.translationFallback = translationFallback;
        return this;
    }

    public LibreTranslateClientConfigBuilder setCorePoolSize(Integer corePoolSize) {
        this.corePoolSize = corePoolSize;
        return this;
    }

    public LibreTranslateClientConfigBuilder setMaxPoolSize(Integer maxPoolSize) {
        this.maxPoolSize = maxPoolSize;
        return this;
    }

    public LibreTranslateClientConfigBuilder setQueueCapacity(Integer queueCapacity) {
        this.queueCapacity = queueCapacity;
        return this;
    }

    public LibreTranslateClientConfigBuilder setKeepAliveDuration(Duration keepAliveDuration) {
        this.keepAliveDuration = keepAliveDuration;
        return this;
    }

    public LibreTranslateClientConfigBuilder setCloseAwaitDuration(Duration closeAwaitDuration) {
        this.closeAwaitDuration = closeAwaitDuration;
        return this;
    }

    public LibreTranslateClientConfigBuilder setOkhttpMaxIdleConnections(Integer okhttpMaxIdleConnections) {
        this.okhttpMaxIdleConnections = okhttpMaxIdleConnections;
        return this;
    }

    public LibreTranslateClientConfigBuilder setOkhttpConnectionKeepAliveDuration(Duration duration) {
        this.okhttpConnectionKeepAliveDuration = duration;
        return this;
    }

    /**
     * <pre>
     * 构建配置对象。
     * </pre>
     *
     * @return 校验后的配置
     */
    public LibreTranslateClientConfig build() {
        LibreTranslateClientConfig config = new LibreTranslateClientConfig();
        config.setBaseUrl(normalizeBaseUrl(Objects.requireNonNull(baseUrl, "baseUrl cannot be null")));
        config.setConnectTimeout(resolveDuration(connectTimeout, Duration.ofSeconds(5), "connectTimeout"));
        config.setReadTimeout(resolveDuration(readTimeout, Duration.ofSeconds(20), "readTimeout"));
        config.setRetryBackoff(resolveDuration(retryBackoff, Duration.ofMillis(300), "retryBackoff"));
        config.setMaxRetries(resolvePositiveOrZero(maxRetries, 2, "maxRetries"));
        config.setApiKey(apiKey);
        config.setRetryEnabled(retryEnabled == null ? Boolean.TRUE : retryEnabled);
        config.setCircuitFailureThreshold(resolvePositive(circuitFailureThreshold, 5, "circuitFailureThreshold"));
        config.setCircuitOpenDuration(
            resolveDuration(circuitOpenDuration, Duration.ofSeconds(30), "circuitOpenDuration")
        );
        config.setCircuitHalfOpenSuccessThreshold(
            resolvePositive(circuitHalfOpenSuccessThreshold, 2, "circuitHalfOpenSuccessThreshold")
        );
        config.setFallbackEnabled(fallbackEnabled == null ? Boolean.FALSE : fallbackEnabled);
        config.setTranslationFallback(resolveFallback(config.getFallbackEnabled(), translationFallback));
        config.setCorePoolSize(resolvePositive(corePoolSize, 4, "corePoolSize"));
        config.setMaxPoolSize(resolvePositive(maxPoolSize, 8, "maxPoolSize"));
        config.setQueueCapacity(resolvePositive(queueCapacity, 200, "queueCapacity"));
        config.setKeepAliveDuration(resolveDuration(keepAliveDuration, Duration.ofSeconds(60), "keepAliveDuration"));
        config.setCloseAwaitDuration(resolveDuration(closeAwaitDuration, Duration.ofSeconds(5), "closeAwaitDuration"));
        config.setOkhttpMaxIdleConnections(resolvePositive(okhttpMaxIdleConnections, 50, "okhttpMaxIdleConnections"));
        config.setOkhttpConnectionKeepAliveDuration(
            resolveDuration(okhttpConnectionKeepAliveDuration, Duration.ofMinutes(5), "okhttpConnectionKeepAliveDuration")
        );
        validatePoolSize(config);
        return config;
    }

    private Duration resolveDuration(Duration value, Duration defaultValue, String fieldName) {
        if (value == null) {
            return defaultValue;
        }
        if (value.isZero() || value.isNegative()) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
        return value;
    }

    private Integer resolvePositive(Integer value, Integer defaultValue, String fieldName) {
        if (value == null) {
            return defaultValue;
        }
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
        return value;
    }

    private Integer resolvePositiveOrZero(Integer value, Integer defaultValue, String fieldName) {
        if (value == null) {
            return defaultValue;
        }
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative");
        }
        return value;
    }

    private String normalizeBaseUrl(String url) {
        String trimmed = url.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("baseUrl cannot be blank");
        }
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            throw new IllegalArgumentException("baseUrl must start with http:// or https://");
        }
        if (trimmed.endsWith("/")) {
            return trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    private TranslationFallback resolveFallback(Boolean fallbackOpen, TranslationFallback fallback) {
        if (Boolean.TRUE.equals(fallbackOpen)) {
            return fallback == null ? new OriginalTextFallback() : fallback;
        }
        return fallback;
    }

    private void validatePoolSize(LibreTranslateClientConfig config) {
        if (config.getCorePoolSize() > config.getMaxPoolSize()) {
            throw new IllegalArgumentException("corePoolSize cannot be greater than maxPoolSize");
        }
    }
}
