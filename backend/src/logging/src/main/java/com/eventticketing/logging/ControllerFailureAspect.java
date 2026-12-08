package com.eventticketing.logging;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Aspect
public class ControllerFailureAspect {
    private static final Logger logger = LoggerFactory.getLogger(ControllerFailureAspect.class);

    @AfterThrowing(pointcut = "execution(public * com.*.*.controller..*(..))"
            + " && @within(org.springframework.web.bind.annotation.RestController)", throwing = "failure")
    public void logFailure(JoinPoint call, Throwable failure) {
        logger.warn("controller_exception operation={} errorType={}",
                call.getSignature().toShortString(), failure.getClass().getSimpleName());
    }
}
