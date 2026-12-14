package com.example.usermanage.aspect;

import com.example.usermanage.annotation.Log;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LogAspect {
    @Around("@annotation(log)")
    public Object recordLog(ProceedingJoinPoint joinPoint, Log log) throws Throwable {
        String method = joinPoint.getSignature().getName();
        System.out.println("【操作日志】" + log.value() + "，方法：" + method);
        long start = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long cost = System.currentTimeMillis() - start;
        System.out.println("【操作日志】完成，耗时 " + cost + "ms");
        return result;
    }
}