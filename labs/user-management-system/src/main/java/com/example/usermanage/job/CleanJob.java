package com.example.usermanage.job;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CleanJob {
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanExpiredData() {
        System.out.println("执行定时清理任务...");
    }
}