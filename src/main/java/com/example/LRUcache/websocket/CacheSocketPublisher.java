package com.example.LRUcache.websocket;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class CacheSocketPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public CacheSocketPublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void broadcastState(Object state) {
        messagingTemplate.convertAndSend("/topic/cache", state);
    }

    public void broadcastMetrics(Object metrics) {
        messagingTemplate.convertAndSend("/topic/metrics", metrics);
    }

    public void broadcastLog(Object log) {
        messagingTemplate.convertAndSend("/topic/logs", log);
    }

    public void broadcastOnlineCount(int count) {
        messagingTemplate.convertAndSend("/topic/online", count);
    }

}
