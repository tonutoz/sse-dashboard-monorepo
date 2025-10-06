package com.example.dashboard.service.controller;

import com.example.dashboard.service.service.SseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class SseController {

    private final SseService sseService;

    @GetMapping(value = "/stream/{clientId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(@PathVariable String clientId) {
        return sseService.subscribe(clientId);
    }

    @PostMapping("/broadcast")
    public void broadcast(@RequestBody BroadcastMessage message) {
        sseService.broadcastToAll(message.getEventType(), message.getData());
    }

    @GetMapping("/clients/count")
    public int getActiveClientCount() {
        return sseService.getActiveClientCount();
    }

    public static class BroadcastMessage {
        private String eventType;
        private Object data;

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