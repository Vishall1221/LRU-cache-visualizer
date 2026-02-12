package com.example.LRUcache.service;

import com.example.LRUcache.model.ActivityLog;
import com.example.LRUcache.model.LRUCache;
import com.example.LRUcache.websocket.CacheSocketPublisher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;

@Service
public class CacheService {

    private final CacheMetrics metrics = new CacheMetrics();
    private final LRUCache cache = new LRUCache(4, metrics);
    private final CacheSocketPublisher publisher;

    // 🔥 Store logs in memory
    private final List<ActivityLog> logs = new LinkedList<>();

    public CacheService(CacheSocketPublisher publisher) {
        this.publisher = publisher;
    }

    private String extractClientIp(HttpServletRequest request) {

        String xfHeader = request.getHeader("X-Forwarded-For");

        if (xfHeader == null) {
            return request.getRemoteAddr();
        }

        return xfHeader.split(",")[0];
    }

    public synchronized void put(int key, int value, HttpServletRequest request) {

        String ip = extractClientIp(request);

        cache.put(key, value);

        ActivityLog log = new ActivityLog(ip, "PUT", key);

        // ✅ Store log
        logs.add(0, log);

        // Limit log size (avoid memory growth)
        if (logs.size() > 200) {
            logs.remove(logs.size() - 1);
        }

        publisher.broadcastState(cache.getState());
        publisher.broadcastMetrics(metrics);
        publisher.broadcastLog(log);
    }

    public synchronized int get(int key, HttpServletRequest request) {

        String ip = extractClientIp(request);

        int result = cache.get(key);

        ActivityLog log = new ActivityLog(ip, "GET", key);

        // ✅ Store log
        logs.add(0, log);

        if (logs.size() > 200) {
            logs.remove(logs.size() - 1);
        }

        publisher.broadcastState(cache.getState());
        publisher.broadcastMetrics(metrics);
        publisher.broadcastLog(log);

        return result;
    }

    public synchronized List<ActivityLog> getLogs() {
        return logs;
    }

    public Object getState() {
        return cache.getState();
    }

    public Object getMetrics() {
        return metrics;
    }

    public synchronized void reset() {
        cache.clear();
        metrics.reset();
        logs.clear();   // 🔥 clear logs also on reset

        publisher.broadcastState(cache.getState());
        publisher.broadcastMetrics(metrics);
    }
}
