package com.library.aspect;

import com.library.dto.Result;
import jakarta.servlet.http.HttpServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Maps error envelopes returned from controller wrappers to their HTTP status.
 */
@Aspect
@Component
public class ResultStatusAspect {

    @Around("within(@org.springframework.web.bind.annotation.RestController *) && execution(public * *(..))")
    public Object applyStatus(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();
        if (result instanceof Result<?> envelope && envelope.getCode() != null && envelope.getCode() >= 400) {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
                HttpServletResponse response = attributes.getResponse();
                HttpStatus status = HttpStatus.resolve(envelope.getCode());
                if (response != null && status != null) {
                    response.setStatus(status.value());
                }
            }
        }
        return result;
    }
}
