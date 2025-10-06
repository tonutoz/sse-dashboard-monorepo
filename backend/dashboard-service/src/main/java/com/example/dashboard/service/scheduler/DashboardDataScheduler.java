package com.example.dashboard.service.scheduler;

import com.example.dashboard.service.service.MessagePublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Component
@EnableScheduling
@RequiredArgsConstructor
public class DashboardDataScheduler {

    private final MessagePublisher messagePublisher;
    private final Random random = new Random();

    @Scheduled(fixedRate = 5000) // 5초마다 실행
    public void sendSystemMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("timestamp", LocalDateTime.now().toString());
        metrics.put("cpuUsage", random.nextInt(100));
        metrics.put("memoryUsage", random.nextInt(100));
        metrics.put("diskUsage", random.nextInt(100));
        metrics.put("networkIO", random.nextInt(1000));

        messagePublisher.publishDashboardEvent("system-metrics", metrics);
    }

    @Scheduled(fixedRate = 3000) // 3초마다 실행
    public void sendUserActivity() {
        Map<String, Object> activity = new HashMap<>();
        activity.put("timestamp", LocalDateTime.now().toString());
        activity.put("activeUsers", random.nextInt(500) + 100);
        activity.put("newRegistrations", random.nextInt(20));
        activity.put("pageViews", random.nextInt(1000) + 500);

        messagePublisher.publishDashboardEvent("user-activity", activity);
    }

    @Scheduled(fixedRate = 10000) // 10초마다 실행
    public void sendBusinessMetrics() {
        Map<String, Object> business = new HashMap<>();
        business.put("timestamp", LocalDateTime.now().toString());
        business.put("revenue", random.nextDouble() * 10000);
        business.put("orders", random.nextInt(50) + 10);
        business.put("conversionRate", random.nextDouble() * 10);

        messagePublisher.publishDashboardEvent("business-metrics", business);
    }
}