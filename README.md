# LibreTranslate SDK

`LibreTranslate-SDK` 是一个基于 Java 17 的生产级客户端，面向 Spring Boot 业务微服务通过 Maven 依赖接入。

## 快速开始

👉 **[查看快速开始指南](QUICKSTART.md)** - 5 分钟完成集成

## 特性

- 支持 `health`、`translate`、`languages` 三个核心接口
- HTTP 客户端基于 `OkHttp`，支持连接池复用
- 集成 **Resilience4j** 提供熔断、重试、限流功能
- 支持降级（熔断或服务异常时可回退）
- 所有请求执行统一使用 `ThreadPoolExecutor`
- 客户端关闭支持优雅回收与超时强制回收
- **Spring Boot Starter** 支持自动配置
- 支持多环境配置（dev、test、prod）

## 文档

- **[快速开始](QUICKSTART.md)** - 业务微服务集成步骤
- **[Spring Boot 集成详细指南](SPRING_BOOT_GUIDE.md)** - 完整配置和最佳实践
- **[改进总结](IMPROVEMENTS.md)** - 技术架构和改进说明

## Maven 依赖

```xml
<dependency>
    <groupId>com.canxiusi</groupId>
    <artifactId>libretranslate-sdk</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

## Spring Boot 集成（推荐）

### 1. 添加配置

在 `application.yml` 中配置：

```yaml
libretranslate:
  # LibreTranslate 服务地址（必填）
  base-url: http://libretranslate.k8s.cluster:5000

  # API Key（可选，如果服务端需要）
  api-key: your-api-key

  # HTTP 超时配置
  connect-timeout: 5s
  read-timeout: 20s
  write-timeout: 20s

  # OkHttp 连接池配置
  okhttp:
    max-idle-connections: 50
    keep-alive-duration: 5m

  # 线程池配置
  thread-pool:
    core-pool-size: 4
    max-pool-size: 8
    queue-capacity: 200
    keep-alive-time: 60s

  # 熔断器配置（基于 Resilience4j）
  circuit-breaker:
    enabled: true
    sliding-window-size: 100
    minimum-number-of-calls: 10
    failure-rate-threshold: 50
    slow-call-rate-threshold: 100
    slow-call-duration-threshold: 3s
    wait-duration-in-open-state: 10s
    permitted-number-of-calls-in-half-open-state: 3

  # 重试配置
  retry:
    enabled: true
    max-attempts: 3
    wait-duration: 100ms
    exponential-backoff-multiplier: 2.0

  # 限流配置（可选）
  rate-limiter:
    enabled: false
    limit-for-period: 10
    limit-refresh-period: 1s
    timeout-duration: 0s

  # 降级配置
  fallback:
    enabled: true
    strategy: original_text  # original_text, empty, custom
```

### 2. 注入使用

```java
@Service
public class TranslationService {

    @Autowired
    private LibreTranslateClient libreTranslateClient;

    public String translate(String text, String sourceLang, String targetLang) {
        TranslateRequest request = new TranslateRequest();
        request.setQ(text);
        request.setSource(sourceLang);
        request.setTarget(targetLang);
        request.setFormat("text");

        TranslateResponse response = libreTranslateClient.translate(request);
        return response.getTranslatedText();
    }
}
```

## 多环境配置

### application-dev.yml

```yaml
libretranslate:
  base-url: http://127.0.0.1:60020
  connect-timeout: 5s
  read-timeout: 20s
  circuit-breaker:
    failure-rate-threshold: 60  # 开发环境更宽松
  retry:
    max-attempts: 2
```

### application-prod.yml

```yaml
libretranslate:
  base-url: http://libretranslate.prod.k8s:5000
  connect-timeout: 3s
  read-timeout: 10s
  okhttp:
    max-idle-connections: 100
    keep-alive-duration: 10m
  thread-pool:
    core-pool-size: 8
    max-pool-size: 16
    queue-capacity: 500
  circuit-breaker:
    failure-rate-threshold: 50
    wait-duration-in-open-state: 30s
  retry:
    max-attempts: 3
    wait-duration: 200ms
```

## 非 Spring Boot 使用方式

### 方式 1：直接构建

```java
DefaultLibreTranslateClient client = DefaultLibreTranslateClient.fromBuilder(
    new LibreTranslateClientConfigBuilder()
        .setBaseUrl("http://127.0.0.1:60020")
        .setConnectTimeout(Duration.ofSeconds(5))
        .setReadTimeout(Duration.ofSeconds(20))
        .setOkhttpMaxIdleConnections(50)
        .setOkhttpConnectionKeepAliveDuration(Duration.ofMinutes(5))
        .setCorePoolSize(4)
        .setMaxPoolSize(8)
        .setQueueCapacity(200)
);
```

### 方式 2：从配置文件加载

```java
Path configPath = Path.of("./config/application-prod.properties");
LibreTranslateClientConfigBuilder builder =
    LibreTranslatePropertiesLoader.fromFile(configPath, "libretranslate");

DefaultLibreTranslateClient client = DefaultLibreTranslateClient.fromBuilder(builder);
```

## 自定义降级策略

实现 `TranslationFallback` 接口：

```java
public class PrefixFallback implements TranslationFallback {
    @Override
    public TranslateResponse fallback(TranslateRequest request, LibreTranslateException exception) {
        TranslateResponse response = new TranslateResponse();
        response.setTranslatedText("[fallback] " + request.getQ());
        return response;
    }
}
```

在 Spring Boot 中注册：

```java
@Configuration
public class LibreTranslateConfig {

    @Bean
    public TranslationFallback customFallback() {
        return new PrefixFallback();
    }
}
```

## 监控熔断器状态

```java
@Service
public class CircuitBreakerMonitor {

    @Autowired
    private CircuitBreaker libreTranslateCircuitBreaker;

    @Scheduled(fixedRate = 10000)
    public void monitorCircuitBreaker() {
        CircuitBreaker.Metrics metrics = libreTranslateCircuitBreaker.getMetrics();
        log.info("CircuitBreaker State: {}, Failure Rate: {}%, Slow Call Rate: {}%",
                libreTranslateCircuitBreaker.getState(),
                metrics.getFailureRate(),
                metrics.getSlowCallRate());
    }
}
```

## API 示例

### 健康检查

```java
HealthResponse health = client.getHealth();
System.out.println("Status: " + health.getStatus());
```

### 翻译文本

```java
TranslateRequest request = new TranslateRequest();
request.setQ("你好世界");
request.setSource("zh");
request.setTarget("en");
request.setFormat("text");

TranslateResponse response = client.translate(request);
System.out.println(response.getTranslatedText());
```

### 获取支持的语言

```java
List<LanguageResponse> languages = client.listLanguages();
languages.forEach(lang ->
    System.out.println(lang.getCode() + ": " + lang.getName())
);
```

## 最佳实践

1. **单例模式**：在 Spring Boot 中，SDK 客户端会自动注册为单例 Bean
2. **优雅关闭**：服务下线时，Spring Boot 会自动调用 `close()` 释放资源
3. **压测调优**：根据实际负载调整线程池、熔断阈值、重试参数
4. **监控告警**：监控熔断器状态，及时发现服务异常
5. **多环境配置**：不同环境使用不同的配置文件

## 配置参数说明

| 参数 | 说明 | 默认值 |
|------|------|--------|
| `base-url` | LibreTranslate 服务地址 | 必填 |
| `api-key` | API Key（如果服务端需要） | 可选 |
| `connect-timeout` | 连接超时 | 5s |
| `read-timeout` | 读取超时 | 20s |
| `circuit-breaker.enabled` | 是否启用熔断器 | true |
| `circuit-breaker.failure-rate-threshold` | 失败率阈值（%） | 50 |
| `circuit-breaker.wait-duration-in-open-state` | OPEN 状态等待时长 | 10s |
| `retry.enabled` | 是否启用重试 | true |
| `retry.max-attempts` | 最大重试次数 | 3 |
| `fallback.enabled` | 是否启用降级 | true |

## 技术栈

- Java 17
- Spring Boot 3.2.0（可选）
- Resilience4j 2.2.0
- OkHttp 4.12.0
- Jackson 2.17.2
- SLF4J 2.0.13

## License

MIT
