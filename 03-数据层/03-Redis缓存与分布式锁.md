# 第13章：Redis 缓存与分布式锁

> MySQL 是「硬盘」，Redis 是「内存」——快几个数量级。这一节给用户系统加 Redis 缓存，并讲分布式锁。

## 场景引入

用户系统里，查用户信息很频繁。每次都查 MySQL，慢且压力大。加一层 Redis 缓存：

- 热门用户数据缓存到 Redis
- 查询先查 Redis，没有再查 MySQL
- 并发场景（如秒杀扣库存）用分布式锁防超卖

## 核心概念

### Redis 是什么

一个**内存数据库**，数据存在内存里，读写极快。业务系统用它干两件事：**缓存**（减轻 MySQL 压力）和**分布式锁**（并发控制）。

### 缓存为什么快

| | MySQL | Redis |
|---|---|---|
| 存储 | 硬盘 | 内存 |
| 速度 | 毫秒级 | 微秒级 |
| 用途 | 持久化数据 | 高频读的临时数据 |

## 前置准备：装 Redis + 加依赖

```bash
brew install redis
brew services start redis   # 启动
redis-cli ping              # 验证：返回 PONG
```

pom.xml 加：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
```

## 手把手实操

### 第 1 步：缓存用户（Cache Aside 模式）

核心三步：先查缓存 → 没有再查库 → 写回缓存。

```java
package com.example.usermanage.service;

import com.example.usermanage.entity.User;
import com.example.usermanage.mapper.UserMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    public UserService(UserMapper userMapper, StringRedisTemplate redis, ObjectMapper objectMapper) {
        this.userMapper = userMapper;
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    public User getUser(Long id) {
        String cacheKey = "user:" + id;

        // 1. 先查缓存
        String json = redis.opsForValue().get(cacheKey);
        if (json != null) {
            try {
                return objectMapper.readValue(json, User.class);  // 命中缓存，直接返回
            } catch (Exception e) {
                // 反序列化失败，忽略，走查库
            }
        }

        // 2. 缓存没有，查 MySQL
        User user = userMapper.selectById(id);
        if (user != null) {
            // 3. 写回缓存，设 10 分钟过期
            try {
                String userJson = objectMapper.writeValueAsString(user);
                redis.opsForValue().set(cacheKey, userJson, Duration.ofMinutes(10));
            } catch (Exception e) {
                // 序列化失败，忽略，不影响主流程
            }
        }
        return user;
    }
}
```

这就是经典的 **Cache Aside 模式**。

### 第 2 步：分布式锁（setIfAbsent）

并发扣库存场景，多个请求同时操作会超卖。用 Redis 的 setIfAbsent 做锁：

```java
public boolean deductStock(Long goodsId) {
    String lockKey = "lock:stock:" + goodsId;

    // 尝试加锁：setIfAbsent = 如果不存在才设置，原子操作
    Boolean locked = redis.opsForValue()
        .setIfAbsent(lockKey, "1", Duration.ofSeconds(10));

    if (Boolean.FALSE.equals(locked)) {
        return false;   // 没拿到锁，别人在扣，放弃或重试
    }

    try {
        // 拿到锁，安全地扣库存
        return doDeduct(goodsId);
    } finally {
        redis.delete(lockKey);   // 释放锁
    }
}
```

> 心智模型：setIfAbsent 就像「抢一个坑位」，谁先 set 成功谁占坑（拿锁），用完 delete 释放。因为是原子操作，不会有两个人同时抢到。

## 运行验证

启动后连续访问 /users/1 两次，第二次会命中缓存（可以在查库的地方打日志，看第二次是否还查库）。

## 深入原理

### 缓存三大问题（面试必考）

| 问题 | 现象 | 对策 |
|---|---|---|
| **穿透** | 查不存在的 key，每次都打到 DB | 缓存空值、布隆过滤器 |
| **击穿** | 热点 key 过期瞬间，大量请求打 DB | 互斥锁、热点 key 不过期 |
| **雪崩** | 大量 key 同时过期，DB 被打垮 | 过期时间加随机值 |

### 序列化问题

StringRedisTemplate 只能存字符串，所以对象要手动转 JSON（上面用 ObjectMapper）。也可以用 RedisTemplate 配 Jackson 序列化，自动处理对象：

```java
@Configuration
public class RedisConfig {
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        // 用 Jackson 序列化 key 和 value
        Jackson2JsonRedisSerializer<Object> serializer = new Jackson2JsonRedisSerializer<>(Object.class);
        template.setValueSerializer(serializer);
        template.setKeySerializer(new StringRedisSerializer());
        return template;
    }
}
```

配好后，RedisTemplate 能直接存对象，不用手动 JSON。

## 常见坑与报错

### 坑 1：缓存和数据库不一致

更新数据时，要同时更新（或删除）缓存。经典做法是「更新数据库后删除缓存」，让下次查询重新加载。

### 坑 2：分布式锁忘记释放

finally 里一定要 delete 释放锁，否则锁一直占着，别人永远拿不到。

### 坑 3：缓存数据过期时间太短或太长

太短缓存命中率低，太长数据容易过期不一致。业务数据一般 5-30 分钟，按实时性要求定。

### 坑 4：Redis 没启动

连接 Redis 报 Connection refused，先 redis-cli ping 确认 Redis 起来了。

## 灵魂拷问

1. Redis 和 MySQL 的本质区别？
2. Cache Aside 模式的三步是什么？
3. setIfAbsent 为什么能做锁？
4. 缓存穿透、击穿、雪崩分别是什么？各自怎么防？
5. 更新数据时怎么保证缓存和数据库一致？

## 本章小结

- Redis 是内存数据库，用于缓存 + 分布式锁。
- 缓存：先查缓存 → 查库 → 写回缓存（Cache Aside）。
- 分布式锁：setIfAbsent 原子加锁，finally 释放。
- 缓存三问题：穿透/击穿/雪崩，各有对策。

## 练习（配合 labs）

跑 labs/ch13-Redis缓存与分布式锁/，看缓存 + 锁代码。

练习：给 listUsers 也加缓存，缓存整个用户列表，5 分钟过期。

下一章 → [第 14 章：登录鉴权与 RBAC 权限](/04-业务通用能力/01-登录鉴权与RBAC权限)
