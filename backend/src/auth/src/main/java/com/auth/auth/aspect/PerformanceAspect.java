package com.auth.auth.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Aspect
@Component
@Order(0)
public class PerformanceAspect {
    private static final Logger logger =
        LoggerFactory.getLogger(PerformanceAspect.class);

    private final long slowThresholdMs;

    public PerformanceAspect(@Value("${performance.slow-threshold-ms:500}") long slowThresholdMs) {
        this.slowThresholdMs = slowThresholdMs;
    }

    @Around("execution(public * com.auth.auth.service..*(..))"
        + " && @within(org.springframework.stereotype.Service)"
        + " && !@annotation(org.springframework.transaction.event.TransactionalEventListener)")
    public Object measurePerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        long started = System.nanoTime();
        String method = joinPoint.getSignature().toShortString();

        try {
            Object result = joinPoint.proceed();
            double elapsedMs = (System.nanoTime() - started) / 1_000_000.0;
            if (elapsedMs >= slowThresholdMs) {
                logger.warn("[SLOW] {} elapsedMs={}", method, elapsedMs);
            } else {
                logger.info("[SUCCESS] {} elapsedMs={}", method, elapsedMs);
            }
            return result;
        } catch (Throwable failure) {
            double elapsedMs = (System.nanoTime() - started) / 1_000_000.0;
            if (failure instanceof AuthenticationException
                    || (failure instanceof ResponseStatusException response
                        && response.getStatusCode().is4xxClientError())) {
                logger.info("[REJECTED] {} elapsedMs={} errorType={}", method, elapsedMs,
                    failure.getClass().getSimpleName());
            } else {
                logger.error("[FAILED] {} elapsedMs={} errorType={}", method, elapsedMs,
                    failure.getClass().getSimpleName());
            }
            throw failure;
        }
    }
}
