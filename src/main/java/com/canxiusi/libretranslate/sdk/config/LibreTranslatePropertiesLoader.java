package com.canxiusi.libretranslate.sdk.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Objects;
import java.util.Properties;

/**
 * <pre>
 * 从配置文件加载 SDK 配置。
 * </pre>
 */
public class LibreTranslatePropertiesLoader {

    private LibreTranslatePropertiesLoader() {
    }

    /**
     * <pre>
     * 从 Properties 对象构建配置构建器。
     * </pre>
     *
     * @param properties 属性集合
     * @param prefix 前缀，例如：libretranslate
     * @return 配置构建器
     */
    public static LibreTranslateClientConfigBuilder fromProperties(Properties properties, String prefix) {
        Objects.requireNonNull(properties, "properties cannot be null");
        String keyPrefix = normalizePrefix(prefix);

        LibreTranslateClientConfigBuilder builder = new LibreTranslateClientConfigBuilder();
        builder.setBaseUrl(requireValue(properties, keyPrefix + "base-url"));
        builder.setConnectTimeout(readDuration(properties, keyPrefix + "connect-timeout", Duration.ofSeconds(5)));
        builder.setReadTimeout(readDuration(properties, keyPrefix + "read-timeout", Duration.ofSeconds(20)));
        builder.setMaxRetries(readInteger(properties, keyPrefix + "max-retries", 2));
        builder.setRetryBackoff(readDuration(properties, keyPrefix + "retry-backoff", Duration.ofMillis(300)));
        builder.setRetryEnabled(readBoolean(properties, keyPrefix + "retry-enabled", true));
        builder.setApiKey(readString(properties, keyPrefix + "api-key"));
        builder.setFallbackEnabled(readBoolean(properties, keyPrefix + "fallback-enabled", false));
        builder.setCircuitFailureThreshold(readInteger(properties, keyPrefix + "circuit-failure-threshold", 5));
        builder.setCircuitOpenDuration(readDuration(properties, keyPrefix + "circuit-open-duration", Duration.ofSeconds(30)));
        builder.setCircuitHalfOpenSuccessThreshold(
            readInteger(properties, keyPrefix + "circuit-half-open-success-threshold", 2)
        );
        builder.setCorePoolSize(readInteger(properties, keyPrefix + "core-pool-size", 4));
        builder.setMaxPoolSize(readInteger(properties, keyPrefix + "max-pool-size", 8));
        builder.setQueueCapacity(readInteger(properties, keyPrefix + "queue-capacity", 200));
        builder.setKeepAliveDuration(readDuration(properties, keyPrefix + "keep-alive-duration", Duration.ofSeconds(60)));
        builder.setCloseAwaitDuration(readDuration(properties, keyPrefix + "close-await-duration", Duration.ofSeconds(5)));
        builder.setOkhttpMaxIdleConnections(readInteger(properties, keyPrefix + "okhttp-max-idle-connections", 50));
        builder.setOkhttpConnectionKeepAliveDuration(
            readDuration(properties, keyPrefix + "okhttp-connection-keep-alive-duration", Duration.ofMinutes(5))
        );
        return builder;
    }

    /**
     * <pre>
     * 从文件加载 Properties 后构建配置构建器。
     * </pre>
     *
     * @param filePath 配置文件路径
     * @param prefix 配置前缀
     * @return 配置构建器
     * @throws IOException 文件读取失败
     */
    public static LibreTranslateClientConfigBuilder fromFile(Path filePath, String prefix) throws IOException {
        Objects.requireNonNull(filePath, "filePath cannot be null");
        Properties properties = new Properties();
        try (InputStream inputStream = Files.newInputStream(filePath)) {
            properties.load(inputStream);
        }
        return fromProperties(properties, prefix);
    }

    private static String normalizePrefix(String prefix) {
        String value = prefix == null || prefix.isBlank() ? "libretranslate" : prefix.trim();
        return value.endsWith(".") ? value : value + ".";
    }

    private static String requireValue(Properties properties, String key) {
        String value = readString(properties, key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("missing required config: " + key);
        }
        return value;
    }

    private static String readString(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static Integer readInteger(Properties properties, String key, Integer defaultValue) {
        String value = readString(properties, key);
        return value == null ? defaultValue : Integer.valueOf(value);
    }

    private static Boolean readBoolean(Properties properties, String key, boolean defaultValue) {
        String value = readString(properties, key);
        return value == null ? defaultValue : Boolean.valueOf(value);
    }

    private static Duration readDuration(Properties properties, String key, Duration defaultValue) {
        String value = readString(properties, key);
        return value == null ? defaultValue : Duration.parse(value);
    }
}
