package com.example.LRUcache.service;

import com.example.LRUcache.websocket.CacheSocketPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class OnlineUserTracker {

    private final AtomicInteger onlineUsers = new AtomicInteger(0);
    private final CacheSocketPublisher publisher;

    public OnlineUserTracker(CacheSocketPublisher publisher) {
        this.publisher = publisher;
    }

    @EventListener
    public void handleWebSocketConnect(SessionConnectedEvent event) {
        int count = onlineUsers.incrementAndGet();
        publisher.broadcastOnlineCount(count);
    }

    @EventListener
    public void handleWebSocketDisconnect(SessionDisconnectEvent event) {
        int count = onlineUsers.decrementAndGet();
        publisher.broadcastOnlineCount(count);
    }

    public int getOnlineUsers() {
        return onlineUsers.get();
    }
}
