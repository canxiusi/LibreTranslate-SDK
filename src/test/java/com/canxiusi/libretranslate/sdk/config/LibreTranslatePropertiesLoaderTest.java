package com.canxiusi.libretranslate.sdk.config;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Properties;

/**
 * <pre>
 * LibreTranslatePropertiesLoader 测试。
 * </pre>
 */
class LibreTranslatePropertiesLoaderTest {

    @Test
    void shouldLoadBaseUrlFromProperties() {
        Properties properties = new Properties();
        properties.setProperty("libretranslate.base-url", "http://127.0.0.1:60020");
        properties.setProperty("libretranslate.connect-timeout", "PT3S");
        properties.setProperty("libretranslate.okhttp-max-idle-connections", "66");

        LibreTranslateClientConfig config = LibreTranslatePropertiesLoader
            .fromProperties(properties, "libretranslate")
            .build();

        Assertions.assertEquals("http://127.0.0.1:60020", config.getBaseUrl());
        Assertions.assertEquals(Duration.ofSeconds(3), config.getConnectTimeout());
        Assertions.assertEquals(66, config.getOkhttpMaxIdleConnections());
    }
}
