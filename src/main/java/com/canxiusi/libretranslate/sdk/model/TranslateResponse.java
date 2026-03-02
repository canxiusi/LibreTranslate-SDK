package com.canxiusi.libretranslate.sdk.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 翻译响应对象
 *
 * <p>LibreTranslate 翻译接口的返回结果</p>
 *
 * <p>示例：</p>
 * <pre>{@code
 * TranslateResponse response = client.translate(request);
 * String translatedText = response.getTranslatedText();
 * System.out.println("翻译结果: " + translatedText);
 * }</pre>
 */
public class TranslateResponse {

    /**
     * 翻译后的文本内容
     *
     * <p>如果翻译失败且启用了降级策略，可能返回原文或自定义降级文本</p>
     */
    @JsonProperty("translatedText")
    private String translatedText;

    public TranslateResponse() {
    }

    /**
     * 获取翻译后的文本内容
     *
     * @return 翻译结果
     */
    public String getTranslatedText() {
        return translatedText;
    }

    /**
     * 设置翻译后的文本内容
     *
     * @param translatedText 翻译结果
     */
    public void setTranslatedText(String translatedText) {
        this.translatedText = translatedText;
    }

    @Override
    public String toString() {
        return "TranslateResponse{" +
            "translatedText='" + translatedText + '\'' +
            '}';
    }
}
