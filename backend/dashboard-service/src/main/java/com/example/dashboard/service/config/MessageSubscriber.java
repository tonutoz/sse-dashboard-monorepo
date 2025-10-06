package com.example.dashboard.service.config;

import com.example.dashboard.service.service.SseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MessageSubscriber {

    private final SseService sseService;
    private final ObjectMapper objectMapper;

    public void receiveMessage(Object message) {
        try {
            DashboardEvent event;
            if (message instanceof String) {
                event = objectMapper.readValue((String) message, DashboardEvent.class);
            } else if (message instanceof DashboardEvent) {
                event = (DashboardEvent) message;
            } else {
                String json = objectMapper.writeValueAsString(message);
                event = objectMapper.readValue(json, DashboardEvent.class);
            }
            sseService.broadcastToAll(event.getEventType(), event.getData());
        } catch (Exception e) {
            // Ignore errors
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