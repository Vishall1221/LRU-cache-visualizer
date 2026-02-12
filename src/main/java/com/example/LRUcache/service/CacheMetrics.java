package com.example.LRUcache.service;

public class CacheMetrics {

    private int hits;
    private int misses;
    private int evictions;

    public synchronized void recordHit() {
        hits++;
    }

    public synchronized void recordMiss() {
        misses++;
    }

    public synchronized void recordEviction() {
        evictions++;
    }

    public synchronized void reset() {
        hits = 0;
        misses = 0;
        evictions = 0;
    }


    public int getHits() {
        return hits;
    }

    public int getMisses() {
        return misses;
    }

    public int getEvictions() {
        return evictions;
    }
}
