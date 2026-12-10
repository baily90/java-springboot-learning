package com.example.demo;

import org.springframework.data.redis.core.StringRedisTemplate;
import java.time.Duration;

class CacheDemo {
    StringRedisTemplate redis;

    // 缓存：先查 Redis，没有再查库
    String getUser(Long id) {
        String json = redis.opsForValue().get("user:" + id);
        if (json != null) return json;
        // ... 查 MySQL ...
        redis.opsForValue().set("user:" + id, "{}", Duration.ofMinutes(10));
        return "{}";
    }

    // 分布式锁：setIfAbsent
    boolean tryLock(String key) {
        Boolean ok = redis.opsForValue().setIfAbsent(key, "1", Duration.ofSeconds(10));
        return Boolean.TRUE.equals(ok);
    }
}
