package com.library.book_service.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceAuditAspect {
    private static final Logger log = LoggerFactory.getLogger(ServiceAuditAspect.class);

    @AfterReturning(pointcut = "execution(* com.library.book_service.service..*.add*(..))"
            + " || execution(* com.library.book_service.service..*.update*(..))"
            + " || execution(* com.library.book_service.service..*.delete*(..))"
            + " || execution(* com.library.book_service.service..*.borrow*(..))"
            + " || execution(* com.library.book_service.service..*.return*(..))",
            returning = "result")
    public void auditChange(JoinPoint jp, Object result) {
        log.info("AUDIT {} args={}", jp.getSignature().toShortString(), java.util.Arrays.toString(jp.getArgs()));
    }

    @AfterThrowing(pointcut = "execution(* com.library.book_service.service..*(..))", throwing = "ex")
    public void logFailure(JoinPoint jp, Throwable ex) {
        log.warn("{} failed: {}: {}", jp.getSignature().toShortString(),
                ex.getClass().getSimpleName(), ex.getMessage());
    }
}
