package com.canxiusi.libretranslate.sdk.model;

/**
 * 支持的语言响应对象
 *
 * <p>LibreTranslate 支持的语言信息</p>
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
 * }</pre>
 */
public class LanguageResponse {

    /**
     * 语言代码
     *
     * <p>ISO 639-1 标准语言代码，例如：</p>
     * <ul>
     *   <li>zh - 中文</li>
     *   <li>en - 英文</li>
     *   <li>ja - 日文</li>
     *   <li>ko - 韩文</li>
     *   <li>fr - 法文</li>
     *   <li>de - 德文</li>
     *   <li>es - 西班牙文</li>
     * </ul>
     */
    private String code;

    /**
     * 语言名称（英文）
     *
     * <p>例如：Chinese、English、Japanese</p>
     */
    private String name;

    public LanguageResponse() {
    }

    /**
     * 获取语言代码
     *
     * @return 语言代码，例如 "zh"、"en"
     */
    public String getCode() {
        return code;
    }

    /**
     * 设置语言代码
     *
     * @param code 语言代码
     */
    public void setCode(String code) {
        this.code = code;
    }

    /**
     * 获取语言名称
     *
     * @return 语言名称（英文），例如 "Chinese"、"English"
     */
    public String getName() {
        return name;
    }

    /**
     * 设置语言名称
     *
     * @param name 语言名称
     */
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "LanguageResponse{" +
            "code='" + code + '\'' +
            ", name='" + name + '\'' +
            '}';
    }
}
