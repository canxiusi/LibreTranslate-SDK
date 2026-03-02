package com.canxiusi.libretranslate.sdk.fallback;

import com.canxiusi.libretranslate.sdk.exception.LibreTranslateException;
import com.canxiusi.libretranslate.sdk.model.TranslateRequest;
import com.canxiusi.libretranslate.sdk.model.TranslateResponse;

/**
 * <pre>
 * 翻译降级策略接口。
 * </pre>
 */
public interface TranslationFallback {

    /**
     * <pre>
     * 在调用失败时构建降级结果。
     * </pre>
     *
     * @param request 请求
     * @param exception 异常
     * @return 降级响应
     */
    TranslateResponse fallback(TranslateRequest request, LibreTranslateException exception);
}
