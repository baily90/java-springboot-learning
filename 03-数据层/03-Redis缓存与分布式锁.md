# 第13章：Redis 缓存与分布式锁

## 引言

MySQL 是「硬盘」，Redis 是「内存」——快几千倍，用来缓存热点数据、做分布式锁。

## 13.1 Redis 是什么

一个**内存数据库**，数据存在内存里，读写极快。业务系统用它干两件事：**缓存**（减轻 MySQL 压力）和**分布式锁**（并发控制）。

## 13.2 缓存：热点数据放 Redis

场景：用户信息查询频繁，每次都查 MySQL 太慢，加一层 Redis：

```java
@Autowired
private StringRedisTemplate redis;

public User getUser(Long id) {
    // 1. 先查缓存
    String json = redis.opsForValue().get("user:" + id);
    if (json != null) {
        return parse(json);   // 命中缓存，直接返回
    }
    // 2. 缓存没有，查 MySQL
    User u = userMapper.selectById(id);
    // 3. 写回缓存，设 10 分钟过期
    redis.opsForValue().set("user:" + id, toJson(u), Duration.ofMinutes(10));
    return u;
}
```

这就是经典的「Cache Aside」模式：先查缓存 → 没有再查库 → 写回缓存。

## 13.3 分布式锁：秒杀防超卖

场景：秒杀时 100 个请求同时扣库存，不加锁会超卖。用 Redis 的 `setIfAbsent` 做锁：

```java
public boolean deductStock(Long goodsId) {
    String lockKey = "lock:stock:" + goodsId;
    // 尝试加锁：只有第一个请求能 set 成功
    Boolean locked = redis.opsForValue()
        .setIfAbsent(lockKey, "1", Duration.ofSeconds(10));

    if (Boolean.TRUE.equals(locked)) {
        try {
            // 拿到锁，安全地扣库存
            return doDeduct(goodsId);
        } finally {
            redis.delete(lockKey);   // 释放锁
        }
    }
    return false;   // 没拿到锁，放弃或重试
}
```

> 心智模型：`setIfAbsent` = 「如果不存在才设置」，天然原子操作，谁先设置成功谁拿锁。对照前端一个全局的互斥标志，但它是跨进程、跨服务器的。

## 灵魂拷问

1. Redis 和 MySQL 的本质区别？
2. Cache Aside 模式的三步是什么？
3. setIfAbsent 为什么能做锁？
4. 缓存过期时间为什么重要？

## 本章小结

- Redis 是内存数据库，用于缓存 + 分布式锁。
- 缓存：先查缓存 → 查库 → 写回缓存。
- 分布式锁：setIfAbsent 原子加锁，finally 释放。

## 翻译练习（配合 labs）

labs/ch13-Redis缓存与分布式锁/ 给了缓存 + 锁的代码骨架。

下一章 → [第 14 章：登录鉴权与 RBAC 权限](/04-业务通用能力/01-登录鉴权与RBAC权限)
