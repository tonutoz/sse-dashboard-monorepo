package com.example.dashboard.service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessagePublisherTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    private ObjectMapper objectMapper;
    private MessagePublisher messagePublisher;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        messagePublisher = new MessagePublisher(redisTemplate, objectMapper);
    }

    @Test
    @DisplayName("대시보드 이벤트가 Redis로 정상적으로 발행된다")
    void publishDashboardEvent_ShouldPublishToRedis() throws Exception {
        // given
        String eventType = "system-metrics";
        Map<String, Object> data = new HashMap<>();
        data.put("cpuUsage", 50);
        data.put("memoryUsage", 70);

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        // when
        messagePublisher.publishDashboardEvent(eventType, data);

        // then
        verify(redisTemplate, times(1))
            .convertAndSend(eq("dashboard-events"), messageCaptor.capture());

        String publishedMessage = messageCaptor.getValue();
        assertThat(publishedMessage).contains("system-metrics");
        assertThat(publishedMessage).contains("cpuUsage");
        assertThat(publishedMessage).contains("memoryUsage");
    }

    @Test
    @DisplayName("여러 이벤트 타입을 발행할 수 있다")
    void publishDashboardEvent_MultipleEventTypes_ShouldPublish() {
        // given
        String[] eventTypes = {"system-metrics", "user-activity", "business-metrics"};
        Map<String, Object> data = new HashMap<>();
        data.put("value", 100);

        // when
        for (String eventType : eventTypes) {
            messagePublisher.publishDashboardEvent(eventType, data);
        }

        // then
        verify(redisTemplate, times(3))
            .convertAndSend(eq("dashboard-events"), anyString());
    }

    @Test
    @DisplayName("빈 데이터로 이벤트를 발행할 수 있다")
    void publishDashboardEvent_WithEmptyData_ShouldPublish() {
        // given
        String eventType = "test-event";
        Map<String, Object> emptyData = new HashMap<>();

        // when
        messagePublisher.publishDashboardEvent(eventType, emptyData);

        // then
        verify(redisTemplate, times(1))
            .convertAndSend(eq("dashboard-events"), anyString());
    }

    @Test
    @DisplayName("복잡한 객체 데이터를 발행할 수 있다")
    void publishDashboardEvent_WithComplexData_ShouldPublish() throws Exception {
        // given
        String eventType = "complex-event";
        Map<String, Object> complexData = new HashMap<>();
        complexData.put("timestamp", "2025-01-01T00:00:00");
        complexData.put("metrics", Map.of("cpu", 50, "memory", 70));
        complexData.put("tags", new String[]{"production", "critical"});

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        // when
        messagePublisher.publishDashboardEvent(eventType, complexData);

        // then
        verify(redisTemplate, times(1))
            .convertAndSend(eq("dashboard-events"), messageCaptor.capture());

        String publishedMessage = messageCaptor.getValue();
        assertThat(publishedMessage).contains("complex-event");
        assertThat(publishedMessage).contains("timestamp");
        assertThat(publishedMessage).contains("metrics");
    }

    @Test
    @DisplayName("Redis 발행 실패 시 예외가 발생하지 않는다")
    void publishDashboardEvent_RedisFailure_ShouldNotThrow() {
        // given
        String eventType = "test-event";
        Map<String, Object> data = new HashMap<>();
        data.put("value", 100);

        doThrow(new RuntimeException("Redis connection failed"))
            .when(redisTemplate).convertAndSend(anyString(), anyString());

        // when & then
        org.junit.jupiter.api.Assertions.assertDoesNotThrow(() ->
            messagePublisher.publishDashboardEvent(eventType, data)
        );
    }
}
