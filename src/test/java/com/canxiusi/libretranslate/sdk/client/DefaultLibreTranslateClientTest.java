package com.canxiusi.libretranslate.sdk.client;

import com.canxiusi.libretranslate.sdk.config.LibreTranslateClientConfigBuilder;
import com.canxiusi.libretranslate.sdk.exception.LibreTranslateClientException;
import com.canxiusi.libretranslate.sdk.exception.LibreTranslateException;
import com.canxiusi.libretranslate.sdk.model.HealthResponse;
import com.canxiusi.libretranslate.sdk.model.TranslateRequest;
import com.canxiusi.libretranslate.sdk.model.TranslateResponse;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.Duration;

/**
 * <pre>
 * DefaultLibreTranslateClient 测试。
 * </pre>
 */
class DefaultLibreTranslateClientTest {

    private MockWebServer mockWebServer;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void shouldGetHealthSuccess() throws LibreTranslateException {
        mockWebServer.enqueue(new MockResponse().setResponseCode(200).setBody("{\"status\":\"ok\"}"));

        DefaultLibreTranslateClient client = buildClient(false);
        try {
            HealthResponse healthResponse = client.getHealth();
            Assertions.assertEquals("ok", healthResponse.getStatus());
        } finally {
            client.close();
        }
    }

    @Test
    void shouldTranslateSuccess() throws LibreTranslateException {
        mockWebServer.enqueue(
            new MockResponse().setResponseCode(200).setBody("{\"translatedText\":\"Hello, world\"}")
        );

        DefaultLibreTranslateClient client = buildClient(false);
        try {
            TranslateResponse response = client.translate(buildRequest("你好世界"));
            Assertions.assertEquals("Hello, world", response.getTranslatedText());
        } finally {
            client.close();
        }
    }

    @Test
    void shouldRetryWhenServerErrorThenSuccess() throws LibreTranslateException {
        mockWebServer.enqueue(new MockResponse().setResponseCode(500).setBody("internal error"));
        mockWebServer.enqueue(new MockResponse().setResponseCode(200).setBody("{\"translatedText\":\"done\"}"));

        DefaultLibreTranslateClient client = buildClient(false);
        try {
            TranslateResponse response = client.translate(buildRequest("测试"));
            Assertions.assertEquals("done", response.getTranslatedText());
            Assertions.assertEquals(2, mockWebServer.getRequestCount());
        } finally {
            client.close();
        }
    }

    @Test
    void shouldThrowClientExceptionWhenBadRequest() {
        mockWebServer.enqueue(new MockResponse().setResponseCode(400).setBody("bad request"));

        DefaultLibreTranslateClient client = buildClient(false);
        try {
            LibreTranslateException ex = Assertions.assertThrows(
                LibreTranslateException.class,
                () -> client.translate(buildRequest("x"))
            );
            Assertions.assertTrue(ex instanceof LibreTranslateClientException);
            Assertions.assertEquals(1, mockWebServer.getRequestCount());
        } finally {
            client.close();
        }
    }

    @Test
    void shouldFallbackToSourceTextWhenCircuitOpen() throws LibreTranslateException {
        // maxRetries=1, 每次 translate 需要 2 个 response (1次原始 + 1次重试)
        mockWebServer.enqueue(new MockResponse().setResponseCode(500).setBody("fail-1"));
        mockWebServer.enqueue(new MockResponse().setResponseCode(500).setBody("fail-2"));
        mockWebServer.enqueue(new MockResponse().setResponseCode(500).setBody("fail-3"));
        mockWebServer.enqueue(new MockResponse().setResponseCode(500).setBody("fail-4"));

        DefaultLibreTranslateClient client = buildClient(true);
        try {
            TranslateResponse firstResponse = client.translate(buildRequest("降级测试"));
            TranslateResponse secondResponse = client.translate(buildRequest("降级测试"));
            Assertions.assertEquals("降级测试", firstResponse.getTranslatedText());
            Assertions.assertEquals("降级测试", secondResponse.getTranslatedText());
        } finally {
            client.close();
        }
    }

    @Test
    void shouldUseCustomFallbackStrategy() throws LibreTranslateException {
        mockWebServer.enqueue(new MockResponse().setResponseCode(500).setBody("fail"));
        mockWebServer.enqueue(new MockResponse().setResponseCode(500).setBody("fail"));

        DefaultLibreTranslateClient client = DefaultLibreTranslateClient.fromBuilder(
            baseBuilder()
                .setFallbackEnabled(true)
                .setTranslationFallback((request, exception) -> {
                    TranslateResponse response = new TranslateResponse();
                    response.setTranslatedText("[fallback] " + request.getQ());
                    return response;
                })
        );

        try {
            TranslateResponse response = client.translate(buildRequest("自定义"));
            Assertions.assertEquals("[fallback] 自定义", response.getTranslatedText());
        } finally {
            client.close();
        }
    }

    private DefaultLibreTranslateClient buildClient(boolean fallbackEnabled) {
        return DefaultLibreTranslateClient.fromBuilder(
            baseBuilder().setFallbackEnabled(fallbackEnabled)
        );
    }

    private LibreTranslateClientConfigBuilder baseBuilder() {
        return new LibreTranslateClientConfigBuilder()
            .setBaseUrl(mockWebServer.url("/").toString())
            .setConnectTimeout(Duration.ofSeconds(2))
            .setReadTimeout(Duration.ofSeconds(3))
            .setMaxRetries(1)
            .setRetryBackoff(Duration.ofMillis(30))
            .setRetryEnabled(true)
            .setCircuitFailureThreshold(1)
            .setCircuitOpenDuration(Duration.ofSeconds(10))
            .setCircuitHalfOpenSuccessThreshold(1)
            .setCorePoolSize(2)
            .setMaxPoolSize(4)
            .setQueueCapacity(50)
            .setKeepAliveDuration(Duration.ofSeconds(30))
            .setCloseAwaitDuration(Duration.ofSeconds(2));
    }

    private TranslateRequest buildRequest(String text) {
        TranslateRequest request = new TranslateRequest();
        request.setQ(text);
        request.setSource("zh");
        request.setTarget("en");
        request.setFormat("text");
        return request;
    }
}
