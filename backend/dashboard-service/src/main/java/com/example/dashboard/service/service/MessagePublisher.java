package com.example.dashboard.service.service;

import com.example.dashboard.service.config.RedisConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessagePublisher {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    public void publishDashboardEvent(String eventType, Object data) {
        try {
            DashboardEvent event = new DashboardEvent(eventType, data);
            String message = objectMapper.writeValueAsString(event);
            redisTemplate.convertAndSend(RedisConfig.DASHBOARD_TOPIC, message);
        } catch (Exception e) {
            // 에러 로깅
            System.err.println("Failed to publish message: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static class DashboardEvent {
        private String eventType;
        private Object data;

        public DashboardEvent() {
            // 기본 생성자 (Jackson 역직렬화용)
        }

        public DashboardEvent(String eventType, Object data) {
            this.eventType = eventType;
            this.data = data;
        }

        public String getEventType() {
            return eventType;
        }

        public void setEventType(String eventType) {
            this.eventType = eventType;
        }

        public Object getData() {
            return data;
        }

        public void setData(Object data) {
            this.data = data;
        }
    }
}