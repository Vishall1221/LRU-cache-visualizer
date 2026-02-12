package com.example.LRUcache.controller;

import com.example.LRUcache.model.ActivityLog;
import com.example.LRUcache.service.CacheService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cache")
@CrossOrigin
public class CacheController {

    private final CacheService service;

    public CacheController(CacheService service) {
        this.service = service;
    }

    @GetMapping("/reset")
    public void reset() {
        service.reset();
    }

    @GetMapping("/logs")
    public List<ActivityLog> logs() {
        return service.getLogs();
    }



    @GetMapping("/put")
    public void put(@RequestParam int key,
                    @RequestParam int value,
                    HttpServletRequest request) {
        service.put(key, value, request);
    }

    @GetMapping("/get")
    public int get(@RequestParam int key,
                   HttpServletRequest request) {
        return service.get(key, request);
    }

    @GetMapping("/state")
    public Object state() {
        return service.getState();
    }

    @GetMapping("/metrics")
    public Object metrics() {
        return service.getMetrics();
    }
}
