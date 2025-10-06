package com.example.dashboard.service.config;

import com.example.dashboard.service.service.SseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageSubscriberTest {

    @Mock
    private SseService sseService;

    private ObjectMapper objectMapper;
    private MessageSubscriber messageSubscriber;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        messageSubscriber = new MessageSubscriber(sseService, objectMapper);
    }

    @Test
    @DisplayName("JSON 문자열 메시지를 수신하고 SSE로 브로드캐스트한다")
    void receiveMessage_WithJsonString_ShouldBroadcast() throws Exception {
        // given
        Map<String, Object> data = new HashMap<>();
        data.put("cpuUsage", 50);
        data.put("memoryUsage", 70);

        MessageSubscriber.DashboardEvent event = new MessageSubscriber.DashboardEvent();
        event.setEventType("system-metrics");
        event.setData(data);

        String jsonMessage = objectMapper.writeValueAsString(event);

        ArgumentCaptor<String> eventTypeCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> dataCaptor = ArgumentCaptor.forClass(Object.class);

        // when
        messageSubscriber.receiveMessage(jsonMessage);

        // then
        verify(sseService, times(1))
            .broadcastToAll(eventTypeCaptor.capture(), dataCaptor.capture());

        assertThat(eventTypeCaptor.getValue()).isEqualTo("system-metrics");
    }

    @Test
    @DisplayName("다양한 이벤트 타입의 메시지를 처리할 수 있다")
    void receiveMessage_DifferentEventTypes_ShouldBroadcast() throws Exception {
        // given
        String[] eventTypes = {"system-metrics", "user-activity", "business-metrics"};

        for (String eventType : eventTypes) {
            MessageSubscriber.DashboardEvent event = new MessageSubscriber.DashboardEvent();
            event.setEventType(eventType);
            event.setData(new HashMap<>());

            String jsonMessage = objectMapper.writeValueAsString(event);

            // when
            messageSubscriber.receiveMessage(jsonMessage);
        }

        // then
        verify(sseService, times(3)).broadcastToAll(anyString(), any());
    }

    @Test
    @DisplayName("복잡한 데이터 구조를 가진 메시지를 처리할 수 있다")
    void receiveMessage_WithComplexData_ShouldBroadcast() throws Exception {
        // given
        Map<String, Object> complexData = new HashMap<>();
        complexData.put("timestamp", "2025-01-01T00:00:00");
        complexData.put("metrics", Map.of("cpu", 50, "memory", 70, "disk", 30));
        complexData.put("tags", new String[]{"production", "critical"});

        MessageSubscriber.DashboardEvent event = new MessageSubscriber.DashboardEvent();
        event.setEventType("complex-metrics");
        event.setData(complexData);

        String jsonMessage = objectMapper.writeValueAsString(event);

        // when
        messageSubscriber.receiveMessage(jsonMessage);

        // then
        verify(sseService, times(1)).broadcastToAll(eq("complex-metrics"), any());
    }

    @Test
    @DisplayName("잘못된 JSON 형식의 메시지는 무시된다")
    void receiveMessage_WithInvalidJson_ShouldNotThrow() {
        // given
        String invalidJson = "{invalid json}";

        // when & then
        org.junit.jupiter.api.Assertions.assertDoesNotThrow(() ->
            messageSubscriber.receiveMessage(invalidJson)
        );

        verify(sseService, never()).broadcastToAll(anyString(), any());
    }

    @Test
    @DisplayName("빈 메시지 수신 시 예외가 발생하지 않는다")
    void receiveMessage_WithEmptyMessage_ShouldNotThrow() {
        // given
        String emptyMessage = "";

        // when & then
        org.junit.jupiter.api.Assertions.assertDoesNotThrow(() ->
            messageSubscriber.receiveMessage(emptyMessage)
        );

        verify(sseService, never()).broadcastToAll(anyString(), any());
    }

    @Test
    @DisplayName("null 메시지 수신 시 예외가 발생하지 않는다")
    void receiveMessage_WithNull_ShouldNotThrow() {
        // when & then
        org.junit.jupiter.api.Assertions.assertDoesNotThrow(() ->
            messageSubscriber.receiveMessage(null)
        );

        verify(sseService, never()).broadcastToAll(anyString(), any());
    }
}
