# Spring Boot 集成指南

本文档介绍如何在 Spring Boot 微服务中集成 LibreTranslate SDK。

## 1. 添加 Maven 依赖

在 `pom.xml` 中添加：

```xml
<dependency>
    <groupId>com.canxiusi</groupId>
    <artifactId>libretranslate-sdk</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

**注意：** SDK 已经内置了 Resilience4j，不需要额外添加 Resilience4j 依赖。

## 2. 配置文件

### 开发环境 (application-dev.yml)

```yaml
libretranslate:
  base-url: http://127.0.0.1:60020
  connect-timeout: 5s
  read-timeout: 20s

  circuit-breaker:
    enabled: true
    failure-rate-threshold: 60  # 开发环境更宽松
    wait-duration-in-open-state: 10s

  retry:
    enabled: true
    max-attempts: 2
    wait-duration: 100ms

  fallback:
    enabled: true
    strategy: original_text
```

### 测试环境 (application-test.yml)

```yaml
libretranslate:
  base-url: http://libretranslate.test.k8s:5000
  connect-timeout: 5s
  read-timeout: 15s

  okhttp:
    max-idle-connections: 50
    keep-alive-duration: 5m

  thread-pool:
    core-pool-size: 4
    max-pool-size: 8
    queue-capacity: 200

  circuit-breaker:
    enabled: true
    failure-rate-threshold: 50
    wait-duration-in-open-state: 15s

  retry:
    enabled: true
    max-attempts: 3
    wait-duration: 100ms
```

### 生产环境 (application-prod.yml)

```yaml
libretranslate:
  base-url: http://libretranslate.prod.k8s:5000
  api-key: ${LIBRETRANSLATE_API_KEY:}  # 从环境变量读取

  connect-timeout: 3s
  read-timeout: 10s
  write-timeout: 10s

  okhttp:
    max-idle-connections: 100
    keep-alive-duration: 10m

  thread-pool:
    core-pool-size: 8
    max-pool-size: 16
    queue-capacity: 500
    keep-alive-time: 60s

  circuit-breaker:
    enabled: true
    sliding-window-size: 100
    minimum-number-of-calls: 10
    failure-rate-threshold: 50
    slow-call-rate-threshold: 100
    slow-call-duration-threshold: 3s
    wait-duration-in-open-state: 30s
    permitted-number-of-calls-in-half-open-state: 3

  retry:
    enabled: true
    max-attempts: 3
    wait-duration: 200ms
    exponential-backoff-multiplier: 2.0

  rate-limiter:
    enabled: false  # 根据需要启用
    limit-for-period: 100
    limit-refresh-period: 1s

  fallback:
    enabled: true
    strategy: original_text
```

## 3. 使用示例

### 基本使用

```java
@Service
public class TranslationService {

    @Autowired
    private LibreTranslateClient libreTranslateClient;

    public String translate(String text, String from, String to) throws LibreTranslateException {
        TranslateRequest request = new TranslateRequest();
        request.setQ(text);
        request.setSource(from);
        request.setTarget(to);
        request.setFormat("text");

        TranslateResponse response = libreTranslateClient.translate(request);
        return response.getTranslatedText();
    }
}
```

### REST API 示例

```java
@RestController
@RequestMapping("/api/translate")
public class TranslationController {

    @Autowired
    private LibreTranslateClient libreTranslateClient;

    @PostMapping
    public ResponseEntity<TranslateResponse> translate(@RequestBody TranslateRequest request) {
        try {
            TranslateResponse response = libreTranslateClient.translate(request);
            return ResponseEntity.ok(response);
        } catch (LibreTranslateException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(null);
        }
    }

    @GetMapping("/languages")
    public ResponseEntity<List<LanguageResponse>> getLanguages() {
        try {
            List<LanguageResponse> languages = libreTranslateClient.listLanguages();
            return ResponseEntity.ok(languages);
        } catch (LibreTranslateException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(List.of());
        }
    }

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> health() {
        try {
            HealthResponse health = libreTranslateClient.getHealth();
            return ResponseEntity.ok(health);
        } catch (LibreTranslateException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
    }
}
```

## 4. 自定义配置

### 自定义降级策略

```java
@Configuration
public class LibreTranslateConfig {

    @Bean
    public TranslationFallback customFallback() {
        return (request, exception) -> {
            TranslateResponse response = new TranslateResponse();
            response.setTranslatedText("[翻译服务暂时不可用] " + request.getQ());
            return response;
        };
    }
}
```

### 监控熔断器状态

```java
@Component
public class CircuitBreakerMonitor {

    private static final Logger log = LoggerFactory.getLogger(CircuitBreakerMonitor.class);

    @Autowired
    private CircuitBreaker libreTranslateCircuitBreaker;

    @Scheduled(fixedRate = 10000)  // 每 10 秒检查一次
    public void monitorCircuitBreaker() {
        CircuitBreaker.Metrics metrics = libreTranslateCircuitBreaker.getMetrics();
        CircuitBreaker.State state = libreTranslateCircuitBreaker.getState();

        log.info("CircuitBreaker State: {}", state);
        log.info("Failure Rate: {}%", metrics.getFailureRate());
        log.info("Slow Call Rate: {}%", metrics.getSlowCallRate());
        log.info("Number of Failed Calls: {}", metrics.getNumberOfFailedCalls());
        log.info("Number of Slow Calls: {}", metrics.getNumberOfSlowCalls());

        // 如果熔断器打开，发送告警
        if (state == CircuitBreaker.State.OPEN) {
            log.error("ALERT: LibreTranslate CircuitBreaker is OPEN!");
            // 发送告警通知（邮件、钉钉、Slack 等）
        }
    }
}
```

### 事件监听

```java
@Configuration
public class Resilience4jEventConfig {

    private static final Logger log = LoggerFactory.getLogger(Resilience4jEventConfig.class);

    @Bean
    public ApplicationListener<ApplicationReadyEvent> circuitBreakerEventListener(
            CircuitBreaker libreTranslateCircuitBreaker) {
        return event -> {
            libreTranslateCircuitBreaker.getEventPublisher()
                    .onStateTransition(e -> log.warn("CircuitBreaker state changed: {} -> {}",
                            e.getStateTransition().getFromState(),
                            e.getStateTransition().getToState()))
                    .onError(e -> log.error("CircuitBreaker error: {}", e.getThrowable().getMessage()))
                    .onSuccess(e -> log.debug("CircuitBreaker success"))
                    .onCallNotPermitted(e -> log.warn("CircuitBreaker call not permitted"));
        };
    }
}
```

## 5. 健康检查集成

```java
@Component
public class LibreTranslateHealthIndicator implements HealthIndicator {

    @Autowired
    private LibreTranslateClient libreTranslateClient;

    @Autowired
    private CircuitBreaker libreTranslateCircuitBreaker;

    @Override
    public Health health() {
        try {
            HealthResponse response = libreTranslateClient.getHealth();
            CircuitBreaker.State state = libreTranslateCircuitBreaker.getState();

            if ("ok".equalsIgnoreCase(response.getStatus()) && state == CircuitBreaker.State.CLOSED) {
                return Health.up()
                        .withDetail("status", response.getStatus())
                        .withDetail("circuitBreakerState", state)
                        .build();
            } else {
                return Health.down()
                        .withDetail("status", response.getStatus())
                        .withDetail("circuitBreakerState", state)
                        .build();
            }
        } catch (Exception e) {
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .withDetail("circuitBreakerState", libreTranslateCircuitBreaker.getState())
                    .build();
        }
    }
}
```

## 6. 指标监控（Prometheus）

如果使用 Spring Boot Actuator + Micrometer：

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
```

Resilience4j 会自动暴露以下指标：

- `resilience4j_circuitbreaker_state` - 熔断器状态
- `resilience4j_circuitbreaker_calls` - 调用次数统计
- `resilience4j_circuitbreaker_failure_rate` - 失败率
- `resilience4j_retry_calls` - 重试次数统计

## 7. 最佳实践

### 7.1 异常处理

```java
@Service
public class TranslationService {

    @Autowired
    private LibreTranslateClient client;

    public String translateSafely(String text, String from, String to) {
        try {
            TranslateRequest request = new TranslateRequest();
            request.setQ(text);
            request.setSource(from);
            request.setTarget(to);

            TranslateResponse response = client.translate(request);
            return response.getTranslatedText();

        } catch (CircuitBreakerOpenException e) {
            log.warn("Circuit breaker is open, using fallback");
            return text;  // 返回原文

        } catch (LibreTranslateTimeoutException e) {
            log.error("Translation timeout", e);
            return text;

        } catch (LibreTranslateException e) {
            log.error("Translation failed", e);
            throw new RuntimeException("Translation service unavailable", e);
        }
    }
}
```

### 7.2 批量翻译优化

```java
@Service
public class BatchTranslationService {

    @Autowired
    private LibreTranslateClient client;

    public List<String> batchTranslate(List<String> texts, String from, String to) {
        return texts.parallelStream()
                .map(text -> {
                    try {
                        TranslateRequest request = new TranslateRequest();
                        request.setQ(text);
                        request.setSource(from);
                        request.setTarget(to);
                        return client.translate(request).getTranslatedText();
                    } catch (Exception e) {
                        log.error("Failed to translate: {}", text, e);
                        return text;  // 失败时返回原文
                    }
                })
                .toList();
    }
}
```

### 7.3 缓存翻译结果

```java
@Service
public class CachedTranslationService {

    @Autowired
    private LibreTranslateClient client;

    @Cacheable(value = "translations", key = "#text + '_' + #from + '_' + #to")
    public String translate(String text, String from, String to) {
        TranslateRequest request = new TranslateRequest();
        request.setQ(text);
        request.setSource(from);
        request.setTarget(to);

        TranslateResponse response = client.translate(request);
        return response.getTranslatedText();
    }
}
```

## 8. 故障排查

### 8.1 熔断器频繁打开

检查配置：
- 降低 `failure-rate-threshold`
- 增加 `minimum-number-of-calls`
- 增加 `wait-duration-in-open-state`

### 8.2 请求超时

调整超时配置：
- 增加 `read-timeout`
- 检查网络延迟
- 检查 LibreTranslate 服务性能

### 8.3 连接池耗尽

调整连接池配置：
- 增加 `okhttp.max-idle-connections`
- 增加 `thread-pool.max-pool-size`
- 检查是否有连接泄漏

## 9. 性能调优

根据实际负载调整以下参数：

| 场景 | 推荐配置 |
|------|---------|
| 低并发（< 10 QPS） | core-pool-size=2, max-pool-size=4 |
| 中并发（10-100 QPS） | core-pool-size=4, max-pool-size=8 |
| 高并发（> 100 QPS） | core-pool-size=8, max-pool-size=16 |

## 10. 环境变量配置

支持通过环境变量覆盖配置：

```bash
export LIBRETRANSLATE_BASE_URL=http://libretranslate.prod.k8s:5000
export LIBRETRANSLATE_API_KEY=your-api-key
```

在 `application.yml` 中引用：

```yaml
libretranslate:
  base-url: ${LIBRETRANSLATE_BASE_URL:http://localhost:5000}
  api-key: ${LIBRETRANSLATE_API_KEY:}
```
