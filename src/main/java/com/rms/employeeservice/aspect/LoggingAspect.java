package com.rms.employeeservice.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    // Pointcut: all methods in controller + service
    @Pointcut("execution(* com.rms.employeeservice.controller..*(..)) || execution(* com.rms.employeeservice.service..*(..))")
    public void applicationPackagePointcut() {}

    @Around("applicationPackagePointcut()")
    public Object logRequestResponse(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();

        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        Object result = null;
        Throwable throwable = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable t) {
            throwable = t;
            throw t;
        } finally {
            long elapsedTime = System.currentTimeMillis() - start;

            log.info("REQ [{}:{}] args={} | RESP={} | duration={}ms {}",
                    className, methodName,
                    Arrays.toString(args),
                    result,
                    elapsedTime,
                    (throwable != null ? "| ERROR=" + throwable.getMessage() : ""));
        }
    }
}


