package com.example.dashboard.service.controller;

import com.example.dashboard.service.service.SseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SseController.class)
class SseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SseService sseService;

    @Test
    @DisplayName("SSE 스트림 구독 시 SseEmitter를 반환한다")
    void subscribe_ShouldReturnSseEmitter() throws Exception {
        // given
        String clientId = "test-client-1";
        SseEmitter mockEmitter = new SseEmitter();
        when(sseService.subscribe(clientId)).thenReturn(mockEmitter);

        // when & then
        mockMvc.perform(get("/api/dashboard/stream/{clientId}", clientId))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.TEXT_EVENT_STREAM_VALUE));

        verify(sseService, times(1)).subscribe(clientId);
    }

    @Test
    @DisplayName("다양한 클라이언트 ID로 구독할 수 있다")
    void subscribe_WithDifferentClientIds_ShouldSubscribe() throws Exception {
        // given
        String[] clientIds = {"client-1", "client-2", "client-3"};
        SseEmitter mockEmitter = new SseEmitter();
        when(sseService.subscribe(anyString())).thenReturn(mockEmitter);

        // when & then
        for (String clientId : clientIds) {
            mockMvc.perform(get("/api/dashboard/stream/{clientId}", clientId))
                .andExpect(status().isOk());
        }

        verify(sseService, times(3)).subscribe(anyString());
    }

    @Test
    @DisplayName("브로드캐스트 메시지를 전송할 수 있다")
    void broadcast_ShouldCallSseService() throws Exception {
        // given
        Map<String, Object> data = new HashMap<>();
        data.put("cpuUsage", 50);
        data.put("memoryUsage", 70);

        SseController.BroadcastMessage message = new SseController.BroadcastMessage();
        message.setEventType("system-metrics");
        message.setData(data);

        String jsonContent = objectMapper.writeValueAsString(message);

        // when & then
        mockMvc.perform(post("/api/dashboard/broadcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonContent))
            .andExpect(status().isOk());

        verify(sseService, times(1)).broadcastToAll("system-metrics", data);
    }

    @Test
    @DisplayName("활성 클라이언트 수를 조회할 수 있다")
    void getActiveClientCount_ShouldReturnCount() throws Exception {
        // given
        when(sseService.getActiveClientCount()).thenReturn(5);

        // when & then
        mockMvc.perform(get("/api/dashboard/clients/count"))
            .andExpect(status().isOk())
            .andExpect(content().string("5"));

        verify(sseService, times(1)).getActiveClientCount();
    }

    @Test
    @DisplayName("활성 클라이언트가 없을 때 0을 반환한다")
    void getActiveClientCount_WithNoClients_ShouldReturnZero() throws Exception {
        // given
        when(sseService.getActiveClientCount()).thenReturn(0);

        // when & then
        mockMvc.perform(get("/api/dashboard/clients/count"))
            .andExpect(status().isOk())
            .andExpect(content().string("0"));
    }

    @Test
    @DisplayName("브로드캐스트 시 빈 데이터도 허용한다")
    void broadcast_WithEmptyData_ShouldSucceed() throws Exception {
        // given
        SseController.BroadcastMessage message = new SseController.BroadcastMessage();
        message.setEventType("test-event");
        message.setData(new HashMap<>());

        String jsonContent = objectMapper.writeValueAsString(message);

        // when & then
        mockMvc.perform(post("/api/dashboard/broadcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonContent))
            .andExpect(status().isOk());

        verify(sseService, times(1)).broadcastToAll(eq("test-event"), any());
    }
}
