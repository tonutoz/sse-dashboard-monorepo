package com.example.dashboard.service.service;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class SseService {

    private final ConcurrentHashMap<String, SseEmitter> emitters = new ConcurrentHashMap<>();
    private final CopyOnWriteArrayList<String> activeClients = new CopyOnWriteArrayList<>();

    public SseEmitter subscribe(String clientId) {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);

        emitter.onCompletion(() -> removeClient(clientId));
        emitter.onTimeout(() -> removeClient(clientId));
        emitter.onError(e -> removeClient(clientId));

        emitters.put(clientId, emitter);
        activeClients.add(clientId);

        try {
            emitter.send(SseEmitter.event()
                .name("connect")
                .data("Connected to dashboard stream: " + clientId));
        } catch (IOException e) {
            removeClient(clientId);
        }

        return emitter;
    }

    public void broadcastToAll(String eventType, Object data) {
        emitters.forEach((clientId, emitter) -> {
            try {
                emitter.send(SseEmitter.event()
                    .name(eventType)
                    .data(data));
            } catch (IOException e) {
                removeClient(clientId);
            }
        });
    }

    public int getActiveClientCount() {
        return activeClients.size();
    }

    private void removeClient(String clientId) {
        emitters.remove(clientId);
        activeClients.remove(clientId);
    }
}