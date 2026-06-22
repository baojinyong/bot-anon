package com.mybot.botanon.service;

import org.springframework.stereotype.Service;

import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// 限流
@Service
public class RateLimitService {

    private final Map<Long, Deque<Long>> userCallTimes = new ConcurrentHashMap<>();

    public boolean isRateLimited(Long userId) {
        long now = System.currentTimeMillis();
        userCallTimes.putIfAbsent(userId, new java.util.ArrayDeque<>());
        Deque<Long> times = userCallTimes.get(userId);
        times.removeIf(t -> now - t > 60_000);
        if (times.size() >= 5) return true;
        times.addLast(now);
        return false;
    }
}