package com.canxiusi.libretranslate.sdk.thread;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * <pre>
 * SDK 命名线程工厂。
 * </pre>
 */
public class NamedThreadFactory implements ThreadFactory {

    private final String threadNamePrefix;
    private final AtomicInteger sequence;

    public NamedThreadFactory(String threadNamePrefix) {
        this.threadNamePrefix = threadNamePrefix;
        this.sequence = new AtomicInteger(1);
    }

    @Override
    public Thread newThread(Runnable runnable) {
        Thread thread = new Thread(runnable);
        thread.setName(threadNamePrefix + "-" + sequence.getAndIncrement());
        thread.setDaemon(false);
        return thread;
    }
}
