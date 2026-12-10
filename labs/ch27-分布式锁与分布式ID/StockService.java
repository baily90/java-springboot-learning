package com.example.order;

import org.springframework.data.redis.core.StringRedisTemplate;
import java.time.Duration;

class StockService {
    StringRedisTemplate redis;

    // 分布式锁
    boolean deductStock(Long goodsId) {
        String lockKey = "lock:stock:" + goodsId;
        Boolean locked = redis.opsForValue().setIfAbsent(lockKey, "1", Duration.ofSeconds(10));
        if (!Boolean.TRUE.equals(locked)) return false;
        try { return doDeduct(goodsId); }
        finally { redis.delete(lockKey); }
    }
    boolean doDeduct(Long id) { return true; }
}
