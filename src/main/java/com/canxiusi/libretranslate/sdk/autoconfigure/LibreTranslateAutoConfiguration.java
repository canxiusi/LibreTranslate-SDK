package com.canxiusi.libretranslate.sdk.autoconfigure;

import com.canxiusi.libretranslate.sdk.client.DefaultLibreTranslateClient;
import com.canxiusi.libretranslate.sdk.client.LibreTranslateClient;
import com.canxiusi.libretranslate.sdk.config.LibreTranslateClientConfig;
import com.canxiusi.libretranslate.sdk.config.LibreTranslateClientConfigBuilder;
import com.canxiusi.libretranslate.sdk.config.LibreTranslateProperties;
import com.canxiusi.libretranslate.sdk.fallback.OriginalTextFallback;
import com.canxiusi.libretranslate.sdk.fallback.TranslationFallback;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * LibreTranslate SDK 自动配置类
 * 支持通过 application.yml/properties 自动配置
 */
@AutoConfiguration
@ConditionalOnClass(LibreTranslateClient.class)
@EnableConfigurationProperties(LibreTranslateProperties.class)
@ConditionalOnProperty(prefix = "libretranslate", name = "base-url")
public class LibreTranslateAutoConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(LibreTranslateAutoConfiguration.class);

    @Bean
    @ConditionalOnMissingBean
    public CircuitBreakerRegistry circuitBreakerRegistry(LibreTranslateProperties properties) {
        return CircuitBreakerRegistry.ofDefaults();
    }

    @Bean
    @ConditionalOnMissingBean
    public RetryRegistry retryRegistry(LibreTranslateProperties properties) {
        return RetryRegistry.ofDefaults();
    }

    @Bean
    @ConditionalOnMissingBean
    public RateLimiterRegistry rateLimiterRegistry(LibreTranslateProperties properties) {
        return RateLimiterRegistry.ofDefaults();
    }

    @Bean
    @ConditionalOnMissingBean(name = "libreTranslateCircuitBreaker")
    @ConditionalOnProperty(prefix = "libretranslate.circuit-breaker", name = "enabled", havingValue = "true", matchIfMissing = true)
    public CircuitBreaker libreTranslateCircuitBreaker(
            LibreTranslateProperties properties,
            CircuitBreakerRegistry registry) {

        LibreTranslateProperties.CircuitBreakerProperties cbProps = properties.getCircuitBreaker();

        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(cbProps.getSlidingWindowSize())
                .minimumNumberOfCalls(cbProps.getMinimumNumberOfCalls())
                .failureRateThreshold(cbProps.getFailureRateThreshold())
                .slowCallRateThreshold(cbProps.getSlowCallRateThreshold())
                .slowCallDurationThreshold(cbProps.getSlowCallDurationThreshold())
                .waitDurationInOpenState(cbProps.getWaitDurationInOpenState())
                .permittedNumberOfCallsInHalfOpenState(cbProps.getPermittedNumberOfCallsInHalfOpenState())
                .build();

        CircuitBreaker circuitBreaker = registry.circuitBreaker("libreTranslate", config);

        logger.info("LibreTranslate CircuitBreaker configured: slidingWindowSize={}, failureRateThreshold={}%",
                cbProps.getSlidingWindowSize(), cbProps.getFailureRateThreshold());

        return circuitBreaker;
    }

    @Bean
    @ConditionalOnMissingBean(name = "libreTranslateRetry")
    @ConditionalOnProperty(prefix = "libretranslate.retry", name = "enabled", havingValue = "true", matchIfMissing = true)
    public Retry libreTranslateRetry(
            LibreTranslateProperties properties,
            RetryRegistry registry) {

        LibreTranslateProperties.RetryProperties retryProps = properties.getRetry();

        RetryConfig config = RetryConfig.custom()
                .maxAttempts(retryProps.getMaxAttempts())
                .waitDuration(retryProps.getWaitDuration())
                .build();

        Retry retry = registry.retry("libreTranslate", config);

        logger.info("LibreTranslate Retry configured: maxAttempts={}, waitDuration={}",
                retryProps.getMaxAttempts(), retryProps.getWaitDuration());

        return retry;
    }

    @Bean
    @ConditionalOnMissingBean(name = "libreTranslateRateLimiter")
    @ConditionalOnProperty(prefix = "libretranslate.rate-limiter", name = "enabled", havingValue = "true")
    public RateLimiter libreTranslateRateLimiter(
            LibreTranslateProperties properties,
            RateLimiterRegistry registry) {

        LibreTranslateProperties.RateLimiterProperties rlProps = properties.getRateLimiter();

        RateLimiterConfig config = RateLimiterConfig.custom()
                .limitForPeriod(rlProps.getLimitForPeriod())
                .limitRefreshPeriod(rlProps.getLimitRefreshPeriod())
                .timeoutDuration(rlProps.getTimeoutDuration())
                .build();

        RateLimiter rateLimiter = registry.rateLimiter("libreTranslate", config);

        logger.info("LibreTranslate RateLimiter configured: limitForPeriod={}, limitRefreshPeriod={}",
                rlProps.getLimitForPeriod(), rlProps.getLimitRefreshPeriod());

        return rateLimiter;
    }

    @Bean
    @ConditionalOnMissingBean
    public TranslationFallback translationFallback(LibreTranslateProperties properties) {
        String strategy = properties.getFallback().getStrategy();
        logger.info("LibreTranslate Fallback strategy: {}", strategy);
        return new OriginalTextFallback();
    }

    @Bean
    @ConditionalOnMissingBean
    public LibreTranslateClient libreTranslateClient(
            LibreTranslateProperties properties,
            CircuitBreaker circuitBreaker,
            Retry retry,
            TranslationFallback fallback) {

        LibreTranslateClientConfig config = new LibreTranslateClientConfigBuilder()
                .setBaseUrl(properties.getBaseUrl())
                .setApiKey(properties.getApiKey())
                .setConnectTimeout(properties.getConnectTimeout())
                .setReadTimeout(properties.getReadTimeout())
                .setOkhttpMaxIdleConnections(properties.getOkhttp().getMaxIdleConnections())
                .setOkhttpConnectionKeepAliveDuration(properties.getOkhttp().getKeepAliveDuration())
                .setCorePoolSize(properties.getThreadPool().getCorePoolSize())
                .setMaxPoolSize(properties.getThreadPool().getMaxPoolSize())
                .setQueueCapacity(properties.getThreadPool().getQueueCapacity())
                .setFallbackEnabled(properties.getFallback().isEnabled())
                .setTranslationFallback(fallback)
                .build();

        DefaultLibreTranslateClient client = new DefaultLibreTranslateClient(config, circuitBreaker, retry);

        logger.info("LibreTranslateClient initialized with baseUrl: {}", properties.getBaseUrl());

        return client;
    }
}
