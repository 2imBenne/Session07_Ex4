package com.session07_bai4.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceExceptionLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(ServiceExceptionLoggingAspect.class);

    @AfterThrowing(
            pointcut = "execution(* com.session07_bai4.service..*(..))",
            throwing  = "ex"
    )
    public void logServiceException(JoinPoint joinPoint, Exception ex) {
        log.error("[AUDIT] Exception tại phương thức: {} | Loại lỗi: {} | Thông điệp: {}",
                joinPoint.getSignature().toShortString(),
                ex.getClass().getSimpleName(),
                ex.getMessage(),
                ex
        );
    }
}
