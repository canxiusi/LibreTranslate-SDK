package com.canxiusi.libretranslate.sdk.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * LibreTranslate SDK 配置属性
 * 支持从 application.yml/properties 读取配置
 */
@ConfigurationProperties(prefix = "libretranslate")
public class LibreTranslateProperties {

    /**
     * LibreTranslate 服务地址（必填）
     * 例如: http://libretranslate.k8s.cluster:5000
     */
    private String baseUrl;

    /**
     * API Key（可选，如果服务端需要）
     */
    private String apiKey;

    /**
     * HTTP 连接超时
     */
    private Duration connectTimeout = Duration.ofSeconds(5);

    /**
     * HTTP 读取超时
     */
    private Duration readTimeout = Duration.ofSeconds(20);

    /**
     * HTTP 写入超时
     */
    private Duration writeTimeout = Duration.ofSeconds(20);

    /**
     * OkHttp 连接池配置
     */
    private OkHttpProperties okhttp = new OkHttpProperties();

    /**
     * 线程池配置
     */
    private ThreadPoolProperties threadPool = new ThreadPoolProperties();

    /**
     * 熔断器配置
     */
    private CircuitBreakerProperties circuitBreaker = new CircuitBreakerProperties();

    /**
     * 重试配置
     */
    private RetryProperties retry = new RetryProperties();

    /**
     * 限流配置
     */
    private RateLimiterProperties rateLimiter = new RateLimiterProperties();

    /**
     * 降级配置
     */
    private FallbackProperties fallback = new FallbackProperties();

    public static class OkHttpProperties {
        /**
         * 最大空闲连接数
         */
        private int maxIdleConnections = 50;

        /**
         * 连接保活时长
         */
        private Duration keepAliveDuration = Duration.ofMinutes(5);

        public int getMaxIdleConnections() {
            return maxIdleConnections;
        }

        public void setMaxIdleConnections(int maxIdleConnections) {
            this.maxIdleConnections = maxIdleConnections;
        }

        public Duration getKeepAliveDuration() {
            return keepAliveDuration;
        }

        public void setKeepAliveDuration(Duration keepAliveDuration) {
            this.keepAliveDuration = keepAliveDuration;
        }
    }

    public static class ThreadPoolProperties {
        private int corePoolSize = 4;
        private int maxPoolSize = 8;
        private int queueCapacity = 200;
        private Duration keepAliveTime = Duration.ofSeconds(60);

        public int getCorePoolSize() {
            return corePoolSize;
        }

        public void setCorePoolSize(int corePoolSize) {
            this.corePoolSize = corePoolSize;
        }

        public int getMaxPoolSize() {
            return maxPoolSize;
        }

        public void setMaxPoolSize(int maxPoolSize) {
            this.maxPoolSize = maxPoolSize;
        }

        public int getQueueCapacity() {
            return queueCapacity;
        }

        public void setQueueCapacity(int queueCapacity) {
            this.queueCapacity = queueCapacity;
        }

        public Duration getKeepAliveTime() {
            return keepAliveTime;
        }

        public void setKeepAliveTime(Duration keepAliveTime) {
            this.keepAliveTime = keepAliveTime;
        }
    }

    public static class CircuitBreakerProperties {
        /**
         * 是否启用熔断器
         */
        private boolean enabled = true;

        /**
         * 滑动窗口大小
         */
        private int slidingWindowSize = 100;

        /**
         * 最小调用次数（达到此次数后才开始计算失败率）
         */
        private int minimumNumberOfCalls = 10;

        /**
         * 失败率阈值（百分比）
         */
        private float failureRateThreshold = 50.0f;

        /**
         * 慢调用率阈值（百分比）
         */
        private float slowCallRateThreshold = 100.0f;

        /**
         * 慢调用时长阈值
         */
        private Duration slowCallDurationThreshold = Duration.ofSeconds(3);

        /**
         * OPEN 状态等待时长
         */
        private Duration waitDurationInOpenState = Duration.ofSeconds(10);

        /**
         * HALF_OPEN 状态允许的调用次数
         */
        private int permittedNumberOfCallsInHalfOpenState = 3;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public int getSlidingWindowSize() {
            return slidingWindowSize;
        }

        public void setSlidingWindowSize(int slidingWindowSize) {
            this.slidingWindowSize = slidingWindowSize;
        }

        public int getMinimumNumberOfCalls() {
            return minimumNumberOfCalls;
        }

        public void setMinimumNumberOfCalls(int minimumNumberOfCalls) {
            this.minimumNumberOfCalls = minimumNumberOfCalls;
        }

        public float getFailureRateThreshold() {
            return failureRateThreshold;
        }

        public void setFailureRateThreshold(float failureRateThreshold) {
            this.failureRateThreshold = failureRateThreshold;
        }

        public float getSlowCallRateThreshold() {
            return slowCallRateThreshold;
        }

        public void setSlowCallRateThreshold(float slowCallRateThreshold) {
            this.slowCallRateThreshold = slowCallRateThreshold;
        }

        public Duration getSlowCallDurationThreshold() {
            return slowCallDurationThreshold;
        }

        public void setSlowCallDurationThreshold(Duration slowCallDurationThreshold) {
            this.slowCallDurationThreshold = slowCallDurationThreshold;
        }

        public Duration getWaitDurationInOpenState() {
            return waitDurationInOpenState;
        }

        public void setWaitDurationInOpenState(Duration waitDurationInOpenState) {
            this.waitDurationInOpenState = waitDurationInOpenState;
        }

        public int getPermittedNumberOfCallsInHalfOpenState() {
            return permittedNumberOfCallsInHalfOpenState;
        }

        public void setPermittedNumberOfCallsInHalfOpenState(int permittedNumberOfCallsInHalfOpenState) {
            this.permittedNumberOfCallsInHalfOpenState = permittedNumberOfCallsInHalfOpenState;
        }
    }

    public static class RetryProperties {
        /**
         * 是否启用重试
         */
        private boolean enabled = true;

        /**
         * 最大重试次数
         */
        private int maxAttempts = 3;

        /**
         * 重试等待时长
         */
        private Duration waitDuration = Duration.ofMillis(100);

        /**
         * 指数退避倍数
         */
        private double exponentialBackoffMultiplier = 2.0;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public int getMaxAttempts() {
            return maxAttempts;
        }

        public void setMaxAttempts(int maxAttempts) {
            this.maxAttempts = maxAttempts;
        }

        public Duration getWaitDuration() {
            return waitDuration;
        }

        public void setWaitDuration(Duration waitDuration) {
            this.waitDuration = waitDuration;
        }

        public double getExponentialBackoffMultiplier() {
            return exponentialBackoffMultiplier;
        }

        public void setExponentialBackoffMultiplier(double exponentialBackoffMultiplier) {
            this.exponentialBackoffMultiplier = exponentialBackoffMultiplier;
        }
    }

    public static class RateLimiterProperties {
        /**
         * 是否启用限流
         */
        private boolean enabled = false;

        /**
         * 时间窗口内允许的请求数
         */
        private int limitForPeriod = 10;

        /**
         * 限流时间窗口
         */
        private Duration limitRefreshPeriod = Duration.ofSeconds(1);

        /**
         * 获取许可的超时时间
         */
        private Duration timeoutDuration = Duration.ZERO;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public int getLimitForPeriod() {
            return limitForPeriod;
        }

        public void setLimitForPeriod(int limitForPeriod) {
            this.limitForPeriod = limitForPeriod;
        }

        public Duration getLimitRefreshPeriod() {
            return limitRefreshPeriod;
        }

        public void setLimitRefreshPeriod(Duration limitRefreshPeriod) {
            this.limitRefreshPeriod = limitRefreshPeriod;
        }

        public Duration getTimeoutDuration() {
            return timeoutDuration;
        }

        public void setTimeoutDuration(Duration timeoutDuration) {
            this.timeoutDuration = timeoutDuration;
        }
    }

    public static class FallbackProperties {
        /**
         * 是否启用降级
         */
        private boolean enabled = true;

        /**
         * 降级策略类型: original_text, empty, custom
         */
        private String strategy = "original_text";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getStrategy() {
            return strategy;
        }

        public void setStrategy(String strategy) {
            this.strategy = strategy;
        }
    }

    // Getters and Setters

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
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

    public Duration getWriteTimeout() {
        return writeTimeout;
    }

    public void setWriteTimeout(Duration writeTimeout) {
        this.writeTimeout = writeTimeout;
    }

    public OkHttpProperties getOkhttp() {
        return okhttp;
    }

    public void setOkhttp(OkHttpProperties okhttp) {
        this.okhttp = okhttp;
    }

    public ThreadPoolProperties getThreadPool() {
        return threadPool;
    }

    public void setThreadPool(ThreadPoolProperties threadPool) {
        this.threadPool = threadPool;
    }

    public CircuitBreakerProperties getCircuitBreaker() {
        return circuitBreaker;
    }

    public void setCircuitBreaker(CircuitBreakerProperties circuitBreaker) {
        this.circuitBreaker = circuitBreaker;
    }

    public RetryProperties getRetry() {
        return retry;
    }

    public void setRetry(RetryProperties retry) {
        this.retry = retry;
    }

    public RateLimiterProperties getRateLimiter() {
        return rateLimiter;
    }

    public void setRateLimiter(RateLimiterProperties rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    public FallbackProperties getFallback() {
        return fallback;
    }

    public void setFallback(FallbackProperties fallback) {
        this.fallback = fallback;
    }
}
