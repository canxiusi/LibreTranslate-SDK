package com.canxiusi.libretranslate.sdk.client;

import com.canxiusi.libretranslate.sdk.config.LibreTranslateClientConfig;
import com.canxiusi.libretranslate.sdk.config.LibreTranslateClientConfigBuilder;
import com.canxiusi.libretranslate.sdk.exception.CircuitBreakerOpenException;
import com.canxiusi.libretranslate.sdk.exception.LibreTranslateClientException;
import com.canxiusi.libretranslate.sdk.exception.LibreTranslateException;
import com.canxiusi.libretranslate.sdk.exception.LibreTranslateServerException;
import com.canxiusi.libretranslate.sdk.exception.LibreTranslateTimeoutException;
import com.canxiusi.libretranslate.sdk.fallback.TranslationFallback;
import com.canxiusi.libretranslate.sdk.model.HealthResponse;
import com.canxiusi.libretranslate.sdk.model.LanguageResponse;
import com.canxiusi.libretranslate.sdk.model.TranslateRequest;
import com.canxiusi.libretranslate.sdk.model.TranslateResponse;
import com.canxiusi.libretranslate.sdk.thread.ThreadPoolProvider;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.decorators.Decorators;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import okhttp3.ConnectionPool;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

/**
 * LibreTranslate 默认客户端实现（集成 Resilience4j）
 */
public class DefaultLibreTranslateClient implements LibreTranslateClient {

    private static final Logger log = LoggerFactory.getLogger(DefaultLibreTranslateClient.class);
    private static final MediaType APPLICATION_JSON = MediaType.get("application/json; charset=utf-8");

    private final LibreTranslateClientConfig config;
    private final OkHttpClient okHttpClient;
    private final ObjectMapper objectMapper;
    private final ThreadPoolExecutor threadPoolExecutor;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;
    private final TranslationFallback translationFallback;

    /**
     * 构造函数（使用 Resilience4j）
     */
    public DefaultLibreTranslateClient(
            LibreTranslateClientConfig config,
            CircuitBreaker circuitBreaker,
            Retry retry) {
        this.config = Objects.requireNonNull(config, "config cannot be null");
        this.circuitBreaker = circuitBreaker;
        this.retry = retry;
        this.threadPoolExecutor = new ThreadPoolProvider().createPool(config);
        ConnectionPool connectionPool = new ConnectionPool(
            config.getOkhttpMaxIdleConnections(),
            config.getOkhttpConnectionKeepAliveDuration().toMillis(),
            TimeUnit.MILLISECONDS
        );
        this.okHttpClient = new OkHttpClient.Builder()
            .connectTimeout(config.getConnectTimeout())
            .readTimeout(config.getReadTimeout())
            .connectionPool(connectionPool)
            .build();
        this.objectMapper = new ObjectMapper();
        this.translationFallback = config.getTranslationFallback();
    }

    /**
     * 兼容旧版构造函数（自动创建默认的 Resilience4j 实例）
     */
    public DefaultLibreTranslateClient(LibreTranslateClientConfig config) {
        this(config, createDefaultCircuitBreaker(config), createDefaultRetry(config));
    }

    /**
     * 使用构建器构建客户端
     */
    public static DefaultLibreTranslateClient fromBuilder(LibreTranslateClientConfigBuilder builder) {
        Objects.requireNonNull(builder, "builder cannot be null");
        return new DefaultLibreTranslateClient(builder.build());
    }

    private static CircuitBreaker createDefaultCircuitBreaker(LibreTranslateClientConfig config) {
        int failureThreshold = config.getCircuitFailureThreshold() != null ? config.getCircuitFailureThreshold() : 5;
        Duration waitDuration = config.getCircuitOpenDuration() != null ? config.getCircuitOpenDuration() : Duration.ofSeconds(10);
        int halfOpenCalls = config.getCircuitHalfOpenSuccessThreshold() != null ? config.getCircuitHalfOpenSuccessThreshold() : 3;

        // maxRetries+1 确保重试过程中不会触发熔断
        int maxRetries = config.getMaxRetries() != null ? config.getMaxRetries() : 0;
        int minCalls = Math.max(failureThreshold, maxRetries + 2);

        CircuitBreakerConfig cbConfig = CircuitBreakerConfig.custom()
                .slidingWindowSize(Math.max(minCalls * 2, 10))
                .minimumNumberOfCalls(minCalls)
                .failureRateThreshold(50.0f)
                .waitDurationInOpenState(waitDuration)
                .permittedNumberOfCallsInHalfOpenState(halfOpenCalls)
                .recordExceptions(RuntimeException.class)
                .build();

        return CircuitBreaker.of("libreTranslate", cbConfig);
    }

    private static Retry createDefaultRetry(LibreTranslateClientConfig config) {
        int maxAttempts = Boolean.TRUE.equals(config.getRetryEnabled()) && config.getMaxRetries() != null
                ? config.getMaxRetries() + 1 : 1;
        Duration waitDuration = config.getRetryBackoff() != null ? config.getRetryBackoff() : Duration.ofMillis(100);

        RetryConfig retryConfig = RetryConfig.custom()
                .maxAttempts(maxAttempts)
                .waitDuration(waitDuration)
                .retryOnException(ex -> {
                    // 直接抛出的异常
                    if (ex instanceof LibreTranslateServerException || ex instanceof LibreTranslateTimeoutException) {
                        return true;
                    }
                    // RuntimeException 包裹的受检异常
                    if (ex instanceof RuntimeException && ex.getCause() != null) {
                        Throwable cause = ex.getCause();
                        return cause instanceof LibreTranslateServerException
                                || cause instanceof LibreTranslateTimeoutException;
                    }
                    return false;
                })
                .build();

        return Retry.of("libreTranslate", retryConfig);
    }

    @Override
    public HealthResponse getHealth() throws LibreTranslateException {
        Request request = new Request.Builder()
            .url(config.getBaseUrl() + "/health")
            .get()
            .build();

        HttpResult response = executeWithResilience(request);
        return parseBody(response.getBody(), HealthResponse.class);
    }

    @Override
    public TranslateResponse translate(TranslateRequest request) throws LibreTranslateException {
        TranslateRequest requestSnapshot = normalizeTranslateRequest(request);
        String requestJson = toJson(requestSnapshot);

        Request httpRequest = new Request.Builder()
            .url(config.getBaseUrl() + "/translate")
            .post(RequestBody.create(requestJson, APPLICATION_JSON))
            .build();

        try {
            HttpResult response = executeWithResilience(httpRequest);
            return parseBody(response.getBody(), TranslateResponse.class);
        } catch (CircuitBreakerOpenException | LibreTranslateServerException | LibreTranslateTimeoutException ex) {
            if (Boolean.TRUE.equals(config.getFallbackEnabled()) && translationFallback != null) {
                log.warn("Fallback applied: reason: {}, sourceText: {}", ex.getMessage(), requestSnapshot.getQ());
                return translationFallback.fallback(requestSnapshot, ex);
            }
            throw ex;
        }
    }

    @Override
    public List<LanguageResponse> listLanguages() throws LibreTranslateException {
        Request request = new Request.Builder()
            .url(config.getBaseUrl() + "/languages")
            .get()
            .build();

        HttpResult response = executeWithResilience(request);
        return parseLanguages(response.getBody());
    }

    @Override
    public void close() {
        threadPoolExecutor.shutdown();
        try {
            if (!threadPoolExecutor.awaitTermination(config.getCloseAwaitDuration().toMillis(), TimeUnit.MILLISECONDS)) {
                List<Runnable> droppedTasks = threadPoolExecutor.shutdownNow();
                log.warn("Thread pool forced shutdown: droppedTasks: {}", droppedTasks.size());
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            log.warn("Interrupted while closing client: {}", ex.getMessage());
            threadPoolExecutor.shutdownNow();
        }
        okHttpClient.connectionPool().evictAll();
    }

    /**
     * 使用 Resilience4j 装饰器执行请求
     */
    private HttpResult executeWithResilience(Request request) throws LibreTranslateException {
        try {
            Supplier<HttpResult> decoratedSupplier = Decorators.ofSupplier(() -> {
                try {
                    return sendRequest(request);
                } catch (LibreTranslateException e) {
                    throw new RuntimeException(e);
                }
            })
            .withCircuitBreaker(circuitBreaker)
            .withRetry(retry)
            .decorate();

            return decoratedSupplier.get();
        } catch (CallNotPermittedException ex) {
            throw new CircuitBreakerOpenException("circuit breaker is open", ex);
        } catch (RuntimeException ex) {
            if (ex.getCause() instanceof LibreTranslateException) {
                throw (LibreTranslateException) ex.getCause();
            }
            throw new LibreTranslateException("request failed", ex);
        }
    }

    /**
     * 发送 HTTP 请求
     */
    private HttpResult sendRequest(Request request) throws LibreTranslateException {
        try {
            Future<HttpResult> future = threadPoolExecutor.submit(() -> executeRequest(request));
            HttpResult result = future.get(config.getReadTimeout().toMillis(), TimeUnit.MILLISECONDS);

            int statusCode = result.getStatusCode();
            if (statusCode >= 200 && statusCode < 300) {
                return result;
            }
            if (statusCode >= 400 && statusCode < 500) {
                throw new LibreTranslateClientException(buildErrorMessage(statusCode, result.getBody()));
            }
            throw new LibreTranslateServerException(buildErrorMessage(statusCode, result.getBody()));

        } catch (TimeoutException ex) {
            throw new LibreTranslateTimeoutException("request timeout", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new LibreTranslateException("request interrupted", ex);
        } catch (ExecutionException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof IOException) {
                throw new LibreTranslateException("io failure", cause);
            }
            throw new LibreTranslateException("request execution failure", ex);
        }
    }

    private HttpResult executeRequest(Request request) throws IOException {
        try (Response response = okHttpClient.newCall(request).execute()) {
            ResponseBody responseBody = response.body();
            String body = responseBody == null ? "" : responseBody.string();
            return new HttpResult(response.code(), body);
        }
    }

    private String buildErrorMessage(int statusCode, String body) {
        return "request failed: status: " + statusCode + ", body: " + body;
    }

    private String toJson(Object value) throws LibreTranslateException {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new LibreTranslateException("failed to serialize request", ex);
        }
    }

    private <T> T parseBody(String responseBody, Class<T> clazz) throws LibreTranslateException {
        try {
            return objectMapper.readValue(responseBody, clazz);
        } catch (JsonProcessingException ex) {
            throw new LibreTranslateException("failed to parse response", ex);
        }
    }

    private List<LanguageResponse> parseLanguages(String responseBody) throws LibreTranslateException {
        try {
            JavaType javaType = objectMapper.getTypeFactory()
                .constructCollectionType(List.class, LanguageResponse.class);
            return objectMapper.readValue(responseBody, javaType);
        } catch (JsonProcessingException ex) {
            throw new LibreTranslateException("failed to parse response", ex);
        }
    }

    private TranslateRequest normalizeTranslateRequest(TranslateRequest request) {
        Objects.requireNonNull(request, "request cannot be null");
        if (request.getQ() == null || request.getQ().isBlank()) {
            throw new IllegalArgumentException("q cannot be blank");
        }
        if (request.getTarget() == null || request.getTarget().isBlank()) {
            throw new IllegalArgumentException("target cannot be blank");
        }
        if (request.getSource() == null || request.getSource().isBlank()) {
            throw new IllegalArgumentException("source cannot be blank");
        }

        TranslateRequest requestSnapshot = new TranslateRequest();
        requestSnapshot.setQ(request.getQ());
        requestSnapshot.setSource(request.getSource());
        requestSnapshot.setTarget(request.getTarget());
        requestSnapshot.setFormat(request.getFormat() == null || request.getFormat().isBlank() ? "text" : request.getFormat());

        if (request.getApiKey() != null && !request.getApiKey().isBlank()) {
            requestSnapshot.setApiKey(request.getApiKey());
        } else if (config.getApiKey() != null && !config.getApiKey().isBlank()) {
            requestSnapshot.setApiKey(config.getApiKey());
        }
        return requestSnapshot;
    }
}
