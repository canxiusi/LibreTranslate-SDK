package com.canxiusi.libretranslate.sdk.circuit;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * <pre>
 * 轻量级熔断器实现。
 * </pre>
 */
public class SimpleCircuitBreaker {

    private final Integer failureThreshold;
    private final Duration openDuration;
    private final Integer halfOpenSuccessThreshold;
    private final AtomicReference<CircuitStateEnum> state;
    private final AtomicInteger failureCount;
    private final AtomicInteger halfOpenSuccessCount;
    private volatile Instant openedAt;

    public SimpleCircuitBreaker(Integer failureThreshold, Duration openDuration, Integer halfOpenSuccessThreshold) {
        this.failureThreshold = failureThreshold;
        this.openDuration = openDuration;
        this.halfOpenSuccessThreshold = halfOpenSuccessThreshold;
        this.state = new AtomicReference<>(CircuitStateEnum.CLOSED);
        this.failureCount = new AtomicInteger(0);
        this.halfOpenSuccessCount = new AtomicInteger(0);
        this.openedAt = Instant.EPOCH;
    }

    public boolean allowRequest() {
        CircuitStateEnum currentState = state.get();
        if (currentState == CircuitStateEnum.CLOSED) {
            return true;
        }
        if (currentState == CircuitStateEnum.OPEN) {
            if (Duration.between(openedAt, Instant.now()).compareTo(openDuration) >= 0) {
                state.compareAndSet(CircuitStateEnum.OPEN, CircuitStateEnum.HALF_OPEN);
                halfOpenSuccessCount.set(0);
                return true;
            }
            return false;
        }
        return true;
    }

    public void onSuccess() {
        CircuitStateEnum currentState = state.get();
        if (currentState == CircuitStateEnum.CLOSED) {
            failureCount.set(0);
            return;
        }
        if (currentState == CircuitStateEnum.HALF_OPEN) {
            int successCount = halfOpenSuccessCount.incrementAndGet();
            if (successCount >= halfOpenSuccessThreshold) {
                state.set(CircuitStateEnum.CLOSED);
                failureCount.set(0);
                halfOpenSuccessCount.set(0);
            }
        }
    }

    public void onFailure() {
        CircuitStateEnum currentState = state.get();
        if (currentState == CircuitStateEnum.HALF_OPEN) {
            openCircuit();
            return;
        }
        int currentFailureCount = failureCount.incrementAndGet();
        if (currentFailureCount >= failureThreshold) {
            openCircuit();
        }
    }

    public CircuitStateEnum getState() {
        return state.get();
    }

    private void openCircuit() {
        state.set(CircuitStateEnum.OPEN);
        openedAt = Instant.now();
        failureCount.set(0);
        halfOpenSuccessCount.set(0);
    }
}
