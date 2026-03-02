package com.canxiusi.libretranslate.sdk.client;

import com.canxiusi.libretranslate.sdk.exception.LibreTranslateException;
import com.canxiusi.libretranslate.sdk.model.HealthResponse;
import com.canxiusi.libretranslate.sdk.model.LanguageResponse;
import com.canxiusi.libretranslate.sdk.model.TranslateRequest;
import com.canxiusi.libretranslate.sdk.model.TranslateResponse;

import java.util.List;

/**
 * LibreTranslate SDK 客户端接口
 *
 * <p>提供 LibreTranslate 翻译服务的核心功能：</p>
 * <ul>
 *   <li>文本翻译 - {@link #translate(TranslateRequest)}</li>
 *   <li>健康检查 - {@link #getHealth()}</li>
 *   <li>语言列表 - {@link #listLanguages()}</li>
 * </ul>
 *
 * <p><b>Spring Boot 集成示例：</b></p>
 * <pre>{@code
 * @Service
 * public class TranslationService {
 *
 *     @Autowired
 *     private LibreTranslateClient libreTranslateClient;
 *
 *     public String translate(String text) throws LibreTranslateException {
 *         TranslateRequest request = new TranslateRequest();
 *         request.setQ(text);
 *         request.setSource("zh");
 *         request.setTarget("en");
 *
 *         TranslateResponse response = libreTranslateClient.translate(request);
 *         return response.getTranslatedText();
 *     }
 * }
 * }</pre>
 *
 * <p><b>非 Spring Boot 使用示例：</b></p>
 * <pre>{@code
 * LibreTranslateClient client = DefaultLibreTranslateClient.fromBuilder(
 *     new LibreTranslateClientConfigBuilder()
 *         .setBaseUrl("http://libretranslate.k8s:5000")
 *         .setConnectTimeout(Duration.ofSeconds(5))
 *         .setReadTimeout(Duration.ofSeconds(20))
 * );
 *
 * try {
 *     TranslateResponse response = client.translate(request);
 *     System.out.println(response.getTranslatedText());
 * } finally {
 *     client.close();
 * }
 * }</pre>
 *
 * <p><b>特性：</b></p>
 * <ul>
 *   <li>自动熔断 - 基于 Resilience4j，失败率超阈值自动熔断</li>
 *   <li>自动重试 - 网络抖动或临时故障自动重试</li>
 *   <li>降级保护 - 熔断或异常时返回原文或自定义降级文本</li>
 *   <li>连接池复用 - 基于 OkHttp 连接池，提高性能</li>
 *   <li>线程池隔离 - 所有请求在独立线程池中执行</li>
 * </ul>
 *
 * @see TranslateRequest
 * @see TranslateResponse
 * @see HealthResponse
 * @see LanguageResponse
 * @see LibreTranslateException
 */
public interface LibreTranslateClient extends AutoCloseable {

    /**
     * 调用健康检查接口
     *
     * <p>用于检查 LibreTranslate 服务是否正常运行</p>
     *
     * <p>示例：</p>
     * <pre>{@code
     * HealthResponse health = client.getHealth();
     * if ("ok".equalsIgnoreCase(health.getStatus())) {
     *     System.out.println("服务正常");
     * }
     * }</pre>
     *
     * @return 健康状态，正常时 status 为 "ok"
     * @throws LibreTranslateException 调用失败时抛出，可能的原因：
     *                                  <ul>
     *                                    <li>网络连接失败</li>
     *                                    <li>服务端返回错误</li>
     *                                    <li>请求超时</li>
     *                                    <li>熔断器打开（{@link com.canxiusi.libretranslate.sdk.exception.CircuitBreakerOpenException}）</li>
     *                                  </ul>
     */
    HealthResponse getHealth() throws LibreTranslateException;

    /**
     * 调用文本翻译接口
     *
     * <p>将文本从源语言翻译为目标语言</p>
     *
     * <p><b>基本示例：</b></p>
     * <pre>{@code
     * TranslateRequest request = new TranslateRequest();
     * request.setQ("你好世界");
     * request.setSource("zh");
     * request.setTarget("en");
     * request.setFormat("text");
     *
     * TranslateResponse response = client.translate(request);
     * System.out.println(response.getTranslatedText()); // 输出: Hello world
     * }</pre>
     *
     * <p><b>HTML 翻译示例：</b></p>
     * <pre>{@code
     * TranslateRequest request = new TranslateRequest();
     * request.setQ("<p>你好<b>世界</b></p>");
     * request.setSource("zh");
     * request.setTarget("en");
     * request.setFormat("html");  // 保留 HTML 标签
     *
     * TranslateResponse response = client.translate(request);
     * System.out.println(response.getTranslatedText()); // 输出: <p>Hello<b>world</b></p>
     * }</pre>
     *
     * <p><b>自动检测源语言：</b></p>
     * <pre>{@code
     * request.setSource("auto");  // 自动检测源语言
     * }</pre>
     *
     * <p><b>降级保护：</b></p>
     * <p>当翻译失败且启用了降级策略时，会返回原文或自定义降级文本，不会抛出异常</p>
     *
     * @param request 翻译请求，必填字段：q（文本）、source（源语言）、target（目标语言）
     * @return 翻译结果，包含翻译后的文本
     * @throws LibreTranslateException 调用失败时抛出（未启用降级或降级失败时），可能的原因：
     *                                  <ul>
     *                                    <li>请求参数不合法（{@link com.canxiusi.libretranslate.sdk.exception.LibreTranslateClientException}）</li>
     *                                    <li>服务端错误（{@link com.canxiusi.libretranslate.sdk.exception.LibreTranslateServerException}）</li>
     *                                    <li>请求超时（{@link com.canxiusi.libretranslate.sdk.exception.LibreTranslateTimeoutException}）</li>
     *                                    <li>熔断器打开（{@link com.canxiusi.libretranslate.sdk.exception.CircuitBreakerOpenException}）</li>
     *                                  </ul>
     * @throws IllegalArgumentException 当 request 为 null 或必填字段为空时抛出
     */
    TranslateResponse translate(TranslateRequest request) throws LibreTranslateException;

    /**
     * 获取支持的语言列表
     *
     * <p>返回 LibreTranslate 服务支持的所有语言及其代码</p>
     *
     * <p>示例：</p>
     * <pre>{@code
     * List<LanguageResponse> languages = client.listLanguages();
     * for (LanguageResponse lang : languages) {
     *     System.out.println(lang.getCode() + ": " + lang.getName());
     * }
     * // 输出：
     * // zh: Chinese
     * // en: English
     * // ja: Japanese
     * // ...
     * }</pre>
     *
     * <p><b>用途：</b></p>
     * <ul>
     *   <li>动态获取支持的语言列表</li>
     *   <li>验证用户输入的语言代码是否有效</li>
     *   <li>构建语言选择器 UI</li>
     * </ul>
     *
     * @return 支持的语言列表，每个元素包含语言代码（code）和名称（name）
     * @throws LibreTranslateException 调用失败时抛出，可能的原因：
     *                                  <ul>
     *                                    <li>网络连接失败</li>
     *                                    <li>服务端返回错误</li>
     *                                    <li>请求超时</li>
     *                                    <li>熔断器打开（{@link com.canxiusi.libretranslate.sdk.exception.CircuitBreakerOpenException}）</li>
     *                                  </ul>
     */
    List<LanguageResponse> listLanguages() throws LibreTranslateException;

    /**
     * 释放客户端资源
     *
     * <p>关闭线程池、连接池等资源，建议在应用关闭时调用</p>
     *
     * <p><b>Spring Boot 环境：</b></p>
     * <p>Spring Boot 会自动调用此方法，无需手动调用</p>
     *
     * <p><b>非 Spring Boot 环境：</b></p>
     * <pre>{@code
     * LibreTranslateClient client = ...;
     * try {
     *     // 使用客户端
     * } finally {
     *     client.close();  // 确保资源释放
     * }
     * }</pre>
     *
     * <p><b>优雅关闭：</b></p>
     * <p>此方法会等待正在执行的请求完成（最多等待配置的超时时间），
     * 超时后强制关闭并丢弃未完成的任务</p>
     */
    @Override
    void close();
}
