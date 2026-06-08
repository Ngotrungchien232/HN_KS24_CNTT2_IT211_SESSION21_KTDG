package com.session21_ktdg.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Pointcut("execution(* com.session21_ktdg.service.AuthService.login(..)) || " +
              "execution(* com.session21_ktdg.service.AuthService.logout(..)) || " +
              "execution(* com.session21_ktdg.service.AuthService.refreshToken(..)) || " +
              "execution(* com.session21_ktdg.service.AuthService.revokeUserAccess(..))")
    public void authServiceOperations() {}

    @Pointcut("within(com.session21_ktdg.controller..*) || within(com.session21_ktdg.service..*)")
    public void applicationPackagePointcut() {}

    @AfterReturning(pointcut = "authServiceOperations()", returning = "result")
    public void logAuthSuccess(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        log.info("HOẠT ĐỘNG: {} thành công.", methodName.toUpperCase());
    }

    @AfterThrowing(pointcut = "applicationPackagePointcut()", throwing = "e")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable e) {
        log.error("NGOẠI LỆ HỆ THỐNG trong {}.{}() với thông báo: {}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                e.getMessage());
    }
}
