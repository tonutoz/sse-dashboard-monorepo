package com.example.dashboard.service.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class SseServiceTest {

    private SseService sseService;

    @BeforeEach
    void setUp() {
        sseService = new SseService();
    }

    @Test
    @DisplayName("클라이언트 구독 시 SseEmitter가 정상적으로 생성된다")
    void subscribe_ShouldReturnSseEmitter() {
        // given
        String clientId = "test-client-1";

        // when
        SseEmitter emitter = sseService.subscribe(clientId);

        // then
        assertThat(emitter).isNotNull();
        assertThat(sseService.getActiveClientCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("동일한 클라이언트가 재구독 시 기존 연결이 유지된다")
    void subscribe_SameClient_ShouldMaintainConnection() {
        // given
        String clientId = "test-client-1";
        sseService.subscribe(clientId);

        // when
        sseService.subscribe(clientId);

        // then
        assertThat(sseService.getActiveClientCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("여러 클라이언트가 동시에 구독할 수 있다")
    void subscribe_MultipleClients_ShouldAllConnect() {
        // given
        String client1 = "test-client-1";
        String client2 = "test-client-2";
        String client3 = "test-client-3";

        // when
        sseService.subscribe(client1);
        sseService.subscribe(client2);
        sseService.subscribe(client3);

        // then
        assertThat(sseService.getActiveClientCount()).isEqualTo(3);
    }

    @Test
    @DisplayName("모든 클라이언트에게 브로드캐스트가 정상적으로 전송된다")
    void broadcastToAll_ShouldSendToAllClients() {
        // given
        String client1 = "test-client-1";
        String client2 = "test-client-2";
        sseService.subscribe(client1);
        sseService.subscribe(client2);

        Map<String, Object> testData = new HashMap<>();
        testData.put("message", "test");
        testData.put("timestamp", "2025-01-01T00:00:00");

        // when & then
        assertDoesNotThrow(() -> sseService.broadcastToAll("test-event", testData));
    }

    @Test
    @DisplayName("빈 데이터로 브로드캐스트해도 예외가 발생하지 않는다")
    void broadcastToAll_WithEmptyData_ShouldNotThrow() {
        // given
        String clientId = "test-client-1";
        sseService.subscribe(clientId);

        // when & then
        assertDoesNotThrow(() -> sseService.broadcastToAll("test-event", new HashMap<>()));
    }

    @Test
    @DisplayName("연결된 클라이언트가 없을 때 브로드캐스트해도 예외가 발생하지 않는다")
    void broadcastToAll_WithNoClients_ShouldNotThrow() {
        // given
        Map<String, Object> testData = new HashMap<>();
        testData.put("message", "test");

        // when & then
        assertDoesNotThrow(() -> sseService.broadcastToAll("test-event", testData));
    }

    @Test
    @DisplayName("활성 클라이언트 수를 정확하게 반환한다")
    void getActiveClientCount_ShouldReturnCorrectCount() {
        // given
        assertThat(sseService.getActiveClientCount()).isEqualTo(0);

        // when
        sseService.subscribe("client-1");
        sseService.subscribe("client-2");

        // then
        assertThat(sseService.getActiveClientCount()).isEqualTo(2);
    }
}
