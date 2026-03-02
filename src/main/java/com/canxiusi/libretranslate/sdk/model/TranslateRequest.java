package com.canxiusi.libretranslate.sdk.model;

/**
 * 翻译请求对象
 *
 * <p>用于调用 LibreTranslate 翻译接口的请求参数</p>
 *
 * <p>示例：</p>
 * <pre>{@code
 * TranslateRequest request = new TranslateRequest();
 * request.setQ("你好世界");
 * request.setSource("zh");
 * request.setTarget("en");
 * request.setFormat("text");
 * }</pre>
 */
public class TranslateRequest {

    /**
     * 待翻译的文本内容（必填）
     *
     * <p>支持纯文本或 HTML 格式（根据 format 字段决定）</p>
     */
    private String q;

    /**
     * 源语言代码（必填）
     *
     * <p>例如：zh（中文）、en（英文）、ja（日文）、auto（自动检测）</p>
     * <p>完整语言列表可通过 {@link com.canxiusi.libretranslate.sdk.client.LibreTranslateClient#listLanguages()} 获取</p>
     */
    private String source;

    /**
     * 目标语言代码（必填）
     *
     * <p>例如：zh（中文）、en（英文）、ja（日文）</p>
     * <p>完整语言列表可通过 {@link com.canxiusi.libretranslate.sdk.client.LibreTranslateClient#listLanguages()} 获取</p>
     */
    private String target;

    /**
     * 文本格式（可选，默认 "text"）
     *
     * <p>可选值：</p>
     * <ul>
     *   <li>text - 纯文本格式</li>
     *   <li>html - HTML 格式（保留 HTML 标签）</li>
     * </ul>
     */
    private String format;

    /**
     * API Key（可选）
     *
     * <p>如果 LibreTranslate 服务端启用了 API Key 验证，需要提供此参数</p>
     * <p>也可以在 SDK 配置中统一设置，无需每次请求都传</p>
     */
    private String apiKey;

    public TranslateRequest() {
    }

    /**
     * 获取待翻译的文本内容
     *
     * @return 待翻译文本
     */
    public String getQ() {
        return q;
    }

    /**
     * 设置待翻译的文本内容
     *
     * @param q 待翻译文本（必填）
     */
    public void setQ(String q) {
        this.q = q;
    }

    /**
     * 获取源语言代码
     *
     * @return 源语言代码
     */
    public String getSource() {
        return source;
    }

    /**
     * 设置源语言代码
     *
     * @param source 源语言代码（必填），例如 "zh"、"en"、"auto"
     */
    public void setSource(String source) {
        this.source = source;
    }

    /**
     * 获取目标语言代码
     *
     * @return 目标语言代码
     */
    public String getTarget() {
        return target;
    }

    /**
     * 设置目标语言代码
     *
     * @param target 目标语言代码（必填），例如 "zh"、"en"
     */
    public void setTarget(String target) {
        this.target = target;
    }

    /**
     * 获取文本格式
     *
     * @return 文本格式
     */
    public String getFormat() {
        return format;
    }

    /**
     * 设置文本格式
     *
     * @param format 文本格式（可选），"text" 或 "html"，默认 "text"
     */
    public void setFormat(String format) {
        this.format = format;
    }

    /**
     * 获取 API Key
     *
     * @return API Key
     */
    public String getApiKey() {
        return apiKey;
    }

    /**
     * 设置 API Key
     *
     * @param apiKey API Key（可选）
     */
    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    @Override
    public String toString() {
        return "TranslateRequest{" +
            "q='" + q + '\'' +
            ", source='" + source + '\'' +
            ", target='" + target + '\'' +
            ", format='" + format + '\'' +
            ", apiKey='" + (apiKey == null ? "null" : "***") + '\'' +
            '}';
    }
}
