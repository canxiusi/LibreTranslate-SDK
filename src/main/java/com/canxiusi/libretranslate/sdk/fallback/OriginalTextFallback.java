package com.canxiusi.libretranslate.sdk.fallback;

import com.canxiusi.libretranslate.sdk.exception.LibreTranslateException;
import com.canxiusi.libretranslate.sdk.model.TranslateRequest;
import com.canxiusi.libretranslate.sdk.model.TranslateResponse;

/**
 * <pre>
 * 默认降级策略：直接返回原文。
 * </pre>
 */
public class OriginalTextFallback implements TranslationFallback {

    @Override
    public TranslateResponse fallback(TranslateRequest request, LibreTranslateException exception) {
        TranslateResponse translateResponse = new TranslateResponse();
        translateResponse.setTranslatedText(request.getQ());
        return translateResponse;
    }
}
