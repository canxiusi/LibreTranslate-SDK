package com.canxiusi.libretranslate.sdk.thread;

import com.canxiusi.libretranslate.sdk.config.LibreTranslateClientConfig;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * <pre>
 * SDK 线程池提供者，统一创建请求执行线程池。
 * </pre>
 */
public class ThreadPoolProvider {

    public ThreadPoolExecutor createPool(LibreTranslateClientConfig config) {
        ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(
            config.getCorePoolSize(),
            config.getMaxPoolSize(),
            config.getKeepAliveDuration().toSeconds(),
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(config.getQueueCapacity()),
            new NamedThreadFactory("libretranslate-sdk-worker"),
            new ThreadPoolExecutor.CallerRunsPolicy()
        );
        threadPoolExecutor.allowCoreThreadTimeOut(false);
        return threadPoolExecutor;
    }
}
