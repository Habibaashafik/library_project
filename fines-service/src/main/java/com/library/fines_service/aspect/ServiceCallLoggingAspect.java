package com.library.fines_service.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceCallLoggingAspect {
    private static final Logger log = LoggerFactory.getLogger(ServiceCallLoggingAspect.class);

    @Before("execution(* com.library.fines_service.service..*(..))")
    public void logServiceCall(JoinPoint joinPoint) {
        log.info("Starting service operation: {}", joinPoint.getSignature().toShortString());
    }

    @AfterReturning(pointcut = "execution(* com.library.fines_service.service..*(..))", returning = "result")
    public void logSuccessfulServiceCall(JoinPoint joinPoint, Object result) {
        log.info("Completed service operation: {}", joinPoint.getSignature().toShortString());
    }
}
