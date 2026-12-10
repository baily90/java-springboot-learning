package com.example.demo;

import org.springframework.scheduling.annotation.*;
import org.springframework.stereotype.Component;
import java.lang.annotation.*;
import org.aspectj.lang.*;
import org.aspectj.lang.annotation.*;

// 定时任务
@Component
class ReportJob {
    @Scheduled(cron = "0 0 2 * * ?")   // 每天凌晨 2 点
    public void dailyReport() { System.out.println("生成报表"); }
}

// 操作日志：自定义注解 + AOP
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@interface Log { String value(); }

@Aspect
@Component
class LogAspect {
    @Around("@annotation(log)")
    public Object record(ProceedingJoinPoint pjp, Log log) throws Throwable {
        System.out.println("记录日志: " + log.value());
        return pjp.proceed();
    }
}
