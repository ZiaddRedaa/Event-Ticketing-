package com.eventticketing.logging;

import java.security.Principal;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

@Aspect
@Order(0)
public class ServiceLoggingAspect {
    private static final Logger logger = LoggerFactory.getLogger(ServiceLoggingAspect.class);
    private static final Pattern USER_ID = Pattern.compile("[1-9][0-9]{0,18}");

    private final long slowThresholdMs;

    public ServiceLoggingAspect(@Value("${performance.slow-threshold-ms:500}") long slowThresholdMs) {
        this.slowThresholdMs = slowThresholdMs;
    }

    @Around("execution(public * com.*.*.service..*(..))"
            + " && (@within(org.springframework.stereotype.Service)"
            + " || @within(org.springframework.stereotype.Component))")
    public Object logOperation(ProceedingJoinPoint call) throws Throwable {
        String operation = call.getSignature().toShortString();
        String actorId = currentActorId();
        long started = System.nanoTime();
        try {
            Object result = call.proceed();
            long duration = elapsedMs(started);
            if (duration >= slowThresholdMs) {
                logger.warn("service_operation outcome=slow operation={} actorId={} durationMs={}",
                        operation, actorId, duration);
            } else {
                logger.info("service_operation outcome=success operation={} actorId={} durationMs={}",
                        operation, actorId, duration);
            }
            return result;
        } catch (Throwable failure) {
            long duration = elapsedMs(started);
            if (failure instanceof ResponseStatusException response && response.getStatusCode().is4xxClientError()) {
                logger.warn("service_operation outcome=rejected operation={} actorId={} durationMs={} status={}",
                        operation, actorId, duration, response.getStatusCode().value());
            } else {
                logger.error("service_operation outcome=failed operation={} actorId={} durationMs={} errorType={}",
                        operation, actorId, duration, failure.getClass().getSimpleName());
            }
            throw failure;
        }
    }

    private long elapsedMs(long started) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
    }

    private String currentActorId() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes request) {
            Principal principal = request.getRequest().getUserPrincipal();
            String name = principal == null ? null : principal.getName();
            if (name != null && USER_ID.matcher(name).matches()) {
                return name;
            }
        }
        return "anonymous";
    }
}
