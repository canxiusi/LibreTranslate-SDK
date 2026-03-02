# 快速开始

## 业务 Spring Boot 微服务集成步骤

### 1. 添加 Maven 依赖

在业务微服务的 `pom.xml` 中添加：

```xml
<dependency>
    <groupId>com.canxiusi</groupId>
    <artifactId>libretranslate-sdk</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置 application.yml

在 `src/main/resources/application.yml` 中添加：

```yaml
libretranslate:
  # LibreTranslate 服务地址（必填）
  base-url: http://libretranslate.k8s.cluster:5000

  # 超时配置
  connect-timeout: 5s
  read-timeout: 20s

  # 熔断器配置
  circuit-breaker:
    enabled: true
    failure-rate-threshold: 50
    wait-duration-in-open-state: 10s

  # 重试配置
  retry:
    enabled: true
    max-attempts: 3
    wait-duration: 100ms

  # 降级配置
  fallback:
    enabled: true
    strategy: original_text
```

### 3. 注入使用

```java
@Service
public class YourBusinessService {

    @Autowired
    private LibreTranslateClient libreTranslateClient;

    public String translateText(String text) throws LibreTranslateException {
        TranslateRequest request = new TranslateRequest();
        request.setQ(text);
        request.setSource("zh");
        request.setTarget("en");
        request.setFormat("text");

        TranslateResponse response = libreTranslateClient.translate(request);
        return response.getTranslatedText();
    }
}
```

## 多环境配置

### application-dev.yml (开发环境)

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

### application-prod.yml (生产环境)

```yaml
libretranslate:
  base-url: http://libretranslate.prod.k8s:5000
  api-key: ${LIBRETRANSLATE_API_KEY:}  # 从环境变量读取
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
    enabled: true
    failure-rate-threshold: 50
    wait-duration-in-open-state: 30s

  retry:
    enabled: true
    max-attempts: 3
    wait-duration: 200ms
```

## 核心特性

### 1. 自动熔断

当翻译服务失败率超过阈值时，熔断器自动打开，后续请求直接走降级逻辑，避免雪崩。

### 2. 自动重试

网络抖动或临时故障时，SDK 自动重试，提高成功率。

### 3. 降级保护

熔断或服务异常时，自动返回原文（或自定义降级策略），保证业务不中断。

### 4. 多环境支持

通过 Spring Profile 切换不同环境配置：

```bash
# 开发环境
java -jar your-app.jar --spring.profiles.active=dev

# 生产环境
java -jar your-app.jar --spring.profiles.active=prod
```

## 常见问题

### Q: SDK 需要额外添加 Resilience4j 依赖吗？

**A:** 不需要。SDK 已经内置了 Resilience4j，直接使用即可。

### Q: 如何自定义降级策略？

**A:** 创建一个 `TranslationFallback` Bean：

```java
@Configuration
public class LibreTranslateConfig {

    @Bean
    public TranslationFallback customFallback() {
        return (request, exception) -> {
            TranslateResponse response = new TranslateResponse();
            response.setTranslatedText("[翻译失败] " + request.getQ());
            return response;
        };
    }
}
```

### Q: 如何监控熔断器状态？

**A:** 注入 `CircuitBreaker` Bean：

```java
@Component
public class CircuitBreakerMonitor {

    @Autowired
    private CircuitBreaker libreTranslateCircuitBreaker;

    @Scheduled(fixedRate = 10000)
    public void monitor() {
        CircuitBreaker.State state = libreTranslateCircuitBreaker.getState();
        CircuitBreaker.Metrics metrics = libreTranslateCircuitBreaker.getMetrics();

        log.info("CircuitBreaker State: {}, Failure Rate: {}%",
                state, metrics.getFailureRate());

        if (state == CircuitBreaker.State.OPEN) {
            // 发送告警
        }
    }
}
```

### Q: 如何在 K8s 中配置？

**A:** 通过 ConfigMap 或环境变量：

```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: app-config
data:
  application.yml: |
    libretranslate:
      base-url: http://libretranslate-service:5000
      connect-timeout: 5s
      read-timeout: 20s
```

或使用环境变量：

```yaml
env:
  - name: LIBRETRANSLATE_BASE_URL
    value: "http://libretranslate-service:5000"
```

在 `application.yml` 中引用：

```yaml
libretranslate:
  base-url: ${LIBRETRANSLATE_BASE_URL:http://localhost:5000}
```

## 更多文档

- [完整配置参数说明](README.md)
- [Spring Boot 集成详细指南](SPRING_BOOT_GUIDE.md)
- [故障排查和性能调优](SPRING_BOOT_GUIDE.md#9-性能调优)
