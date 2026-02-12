package com.example.LRUcache.model;

import java.time.LocalDateTime;

public class ActivityLog {

    private String ip;
    private String operation;
    private int key;
    private LocalDateTime timestamp;

    public ActivityLog(String ip, String operation, int key) {
        this.ip = ip;
        this.operation = operation;
        this.key = key;
        this.timestamp = LocalDateTime.now();
    }

    public String getIp() { return ip; }
    public String getOperation() { return operation; }
    public int getKey() { return key; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
