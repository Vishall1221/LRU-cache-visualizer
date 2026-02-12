package com.example.LRUcache.model;

import com.example.LRUcache.service.CacheMetrics;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class LRUCache {

    class Node {
        int key;
        int value;
        Node prev;
        Node next;

        Node(int key, int value) {
            this.key = key;
            this.value = value;
        }
    }

    private final int capacity;
    private final HashMap<Integer, Node> map;
    private final Node head;
    private final Node tail;
    private final CacheMetrics metrics;

    public LRUCache(int capacity, CacheMetrics metrics) {
        this.capacity = capacity;
        this.metrics = metrics;
        this.map = new HashMap<>();

        head = new Node(-1, -1);
        tail = new Node(-1, -1);

        head.next = tail;
        tail.prev = head;
    }

    public synchronized int get(int key) {
        Node node = map.get(key);

        if (node == null) {
            metrics.recordMiss();
            return -1;
        }

        remove(node);
        insertAtFront(node);
        metrics.recordHit();
        return node.value;
    }

    public synchronized void put(int key, int value) {

        Node node = map.get(key);

        if (node != null) {
            node.value = value;
            remove(node);
            insertAtFront(node);
            return;
        }

        if (map.size() == capacity) {
            Node lru = tail.prev;
            remove(lru);
            map.remove(lru.key);
            metrics.recordEviction();
        }

        Node newNode = new Node(key, value);
        insertAtFront(newNode);
        map.put(key, newNode);
    }

    private void remove(Node node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void insertAtFront(Node node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    public synchronized void clear() {
        map.clear();
        head.next = tail;
        tail.prev = head;
    }

    public synchronized List<Integer> getState() {
        List<Integer> list = new ArrayList<>();
        Node curr = head.next;

        while (curr != tail) {
            list.add(curr.key);
            curr = curr.next;
        }

        return list;
    }
}
