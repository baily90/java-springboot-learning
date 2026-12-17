# 第13章：Redis 缓存与分布式锁

## 场景引入

秒杀时，扣库存的接口被几十万人同时打。如果不加锁，两个请求同时读到"库存剩 1 件"，都下单成功——超卖了。你加了锁，结果又出了新事故：**锁的过期时间到了，任务还没执行完，锁自动释放，另一个请求抢到锁，前一个请求执行完释放时，把别人的锁给删了**。

缓存和分布式锁，看着简单，坑极深。这一章把这些坑一个个拆开讲透——**尤其是那些"你不踩一次就不知道"的细节**。

## 核心概念

### 一句话说清它解决什么问题

**缓存解决"重复读相同数据"的性能问题；分布式锁解决"多实例并发下，同一时刻只能有一个操作执行"的一致性问题。**

### 通俗理解

- 缓存 = 常用数据抄一份放内存，少去数据库翻。
- 分布式锁 = 多人抢一个"令牌"，抢到的才能进房间办事，办完交还令牌。但"令牌"要处理各种意外：持有人死了怎么办（过期）、还错人怎么办（误删）。

### 深入原理（机制级）

#### 1. 缓存：Cache Aside 三步

```java
// 读：先查缓存 → 没有查库 → 写回缓存
public User getUser(Long id) {
    String key = "user:" + id;
    String json = redis.get(key);
    if (json != null) return JSON.parseObject(json, User.class);   // 命中缓存

    User user = userMapper.selectById(id);                          // 查库
    if (user != null) redis.set(key, JSON.toJSONString(user), 60);  // 写缓存，60 秒
    return user;
}

// 写：先更新数据库 → 再删缓存
public void updateUser(User user) {
    userMapper.updateById(user);      // 更新库
    redis.del("user:" + user.getId()); // 删缓存（不是更新缓存）
}
```

关键机制：**写操作是"更新库 + 删缓存"，不是"更新缓存"**——因为并发写时"更新缓存"会写进脏数据，而"删缓存"后下一次读会从数据库读最新值重建。

#### 2. 缓存的三大经典问题

| 问题 | 场景 | 解法 |
|------|------|------|
| **穿透** | 查不存在的 key，缓存永远不命中，直接打库 | 空值缓存 / 布隆过滤器 |
| **击穿** | 热点 key 过期瞬间，海量请求同时打库 | 互斥锁（只让一个去查库重建） |
| **雪崩** | 大量 key 同时过期，数据库瞬间被打崩 | TTL 加随机抖动 |

#### 3. 分布式锁的正确实现：SET NX EX

用 Redis 实现分布式锁，核心是**一条原子命令**：

```bash
SET lock_key unique_value NX EX 30
# NX = 只有 key 不存在才成功（抢锁）
# EX 30 = 30 秒过期（防死锁）
```

```java
// 抢锁
String token = UUID.randomUUID().toString();
Boolean locked = redis.opsForValue().setIfAbsent("lock:order:" + id, token, 30, TimeUnit.SECONDS);
if (Boolean.TRUE.equals(locked)) {
    try {
        // 执行业务（扣库存）
    } finally {
        // 释放锁：见下面的 Lua 脚本
    }
}
```

关键机制：**`setIfAbsent`（对应 SET NX）保证"抢锁"是原子的**——多实例同时抢，只有一个成功。`EX 30` 保证锁自动过期，防止"抢到锁的实例崩溃了，锁永远不释放"。

#### 4. 坑 1：锁过期误删别人的锁（必须用 Lua 释放）

**场景**：A 抢到锁，业务执行了 35 秒，但锁 30 秒就过期了。B 在 30 秒后抢到锁开始执行。A 执行完，释放锁——结果**把 B 的锁删了**。

**解法**：释放锁时，用 **Lua 脚本原子校验"这把锁是不是我的"**：

```java
String script =
    "if redis.call('get', KEYS[1]) == ARGV[1] then " +
    "    return redis.call('del', KEYS[1]) " +
    "else return 0 end";
redis.execute(new DefaultRedisScript<>(script, Long.class),
    Collections.singletonList(lockKey), token);
```

Lua 脚本的逻辑：**"如果锁的值是我存的 token，才删；否则不动"**。这样 A 释放时发现锁已经不是自己的了（值变成了 B 的 token），就不会误删。**这是分布式锁最经典的坑，漏了这个细节就会出"锁失效 + 误删"的事故。**

#### 5. 坑 2：锁过期了任务没做完（Redisson 看门狗）

即使释放锁不会误删，还有个问题：**锁 30 秒过期了，但业务要跑 60 秒**——锁过期后，别的实例就进来了，锁形同虚设。

**解法**：用 **Redisson**（成熟的 Redis 客户端），它内置了**看门狗（watchdog）机制**——自动给锁续期：

```java
RLock lock = redisson.getLock("lock:order:" + id);
lock.lock();                 // 默认 30 秒，看门狗自动续期
try {
    // 业务执行多久，锁就续多久，不会中途过期
} finally {
    lock.unlock();
}
```

关键机制：Redisson 的看门狗会**每 10 秒检查一次，如果锁还被持有，就自动续期到 30 秒**——这样"业务没执行完，锁不会过期"。它还是**可重入锁**（同一线程能重复加锁）。

### 行业最佳实践怎么用

- **缓存用 Cache Aside（更新库 + 删缓存）**，TTL 加随机抖动防雪崩。
- **分布式锁优先用 Redisson**（看门狗 + 可重入 + 释放安全），别自己手写 SET NX 又漏了 Lua 释放。
- **锁的粒度要细**：锁"某个商品的库存"，而不是锁"整个下单"——粒度越粗，并发越低。
- **锁内不要做耗时操作**（调第三方、发邮件），锁持有越久，并发越低、越容易超时。

## 概念辨析

| 易混点 | 区别 |
|--------|------|
| **穿透 vs 击穿 vs 雪崩** | 穿透=查不存在的数据；击穿=热点 key 失效；雪崩=大量 key 同时失效。 |
| **更新缓存 vs 删缓存** | 更新缓存可能写脏数据；删缓存（Cache Aside）更安全。 |
| **SET NX 自己写 vs Redisson** | 自己写要处理误删、续期；Redisson 内置看门狗和可重入。 |
| **本地锁 vs 分布式锁** | 本地锁只锁单进程；分布式锁跨实例（Redis）。 |

## 灵魂拷问

**Q1：为什么分布式锁的释放必须用 Lua 脚本，不能直接 del？**

因为"判断锁是我的"和"删除锁"是两个操作，中间可能被打断。直接 del 会误删别人的锁（A 锁过期 → B 抢到 → A 直接 del 删了 B 的锁）。Lua 脚本把"判断 + 删除"变成一个**原子操作**，Redis 执行 Lua 时不会被打断。**这是分布式锁最经典的坑。**

**Q2：为什么锁要有过期时间（TTL）？**

因为抢到锁的实例可能**崩溃**，锁永远不释放，其他实例永远抢不到，任务再也不执行。TTL 是"自动释放"的兜底。**但 TTL 又带来"任务没做完锁过期"的问题，所以 Redisson 用看门狗续期解决。**

**Q3：为什么锁内不能做耗时操作？**

两个原因：① 锁持有越久，其他请求等待越久，并发越低；② 耗时操作容易超过 TTL，导致锁过期、别的实例进来（锁失效）。**锁的粒度要细、持有时间要短。**

**Q4：为什么缓存雪崩要加随机抖动？**

因为大量 key 如果同一时刻过期，缓存集体失效，所有请求同时打库（雪崩）。TTL 加随机值，把过期时间错开，避免"同时失效"的瞬间。**随机化是分布式系统里消峰的常用手段。**

## 最佳实践

**DO ✅**

- 缓存 Cache Aside + TTL 随机抖动。
- 分布式锁用 Redisson（看门狗 + 可重入 + 释放安全）。
- 锁粒度细、持有时间短。

**DON'T ❌**

- 不要手写 SET NX 却漏了 Lua 原子释放。
- 不要缓存强一致数据（余额、库存扣减结果）。
- 不要在锁内做耗时 IO。

## 代码实战

电商扣库存：Redisson 分布式锁防超卖。

```java
@Service
public class StockService {
    private final RedissonClient redisson;
    private final ProductMapper productMapper;

    @Transactional
    public boolean deductStock(Long productId, int qty) {
        RLock lock = redisson.getLock("lock:stock:" + productId);  // 细粒度：锁单个商品
        lock.lock();
        try {
            Product product = productMapper.selectById(productId);
            if (product.getStock() < qty) {
                return false;          // 库存不足
            }
            product.setStock(product.getStock() - qty);
            productMapper.updateById(product);
            return true;
        } finally {
            lock.unlock();              // Redisson 自动处理"是不是我的锁"和续期
        }
    }
}
```

## 实操练习

1. 给用户查询加 Redis 缓存（Cache Aside）。
2. 用 Redisson 实现扣库存分布式锁。
3. 故意让锁 TTL 很短，观察手写 SET NX（不配 Lua 释放）会不会误删别人的锁。

**验收标准：**

- [ ] 缓存命中时不查库（日志验证）
- [ ] 并发扣库存不超卖（两个请求同时扣，库存只减一次）
- [ ] 能说清"锁过期误删"的完整场景和 Lua 释放的原理

## 踩坑与排障

**坑 1：分布式锁误删别人的锁**

- **症状**：偶发超卖，或锁"失效"了。
- **根因**：锁 TTL 过期后，别的实例抢到锁，前一个实例释放时直接 del，删了别人的锁。
- **修复**：释放用 Lua 脚本校验 token；或用 Redisson（自动处理）。

**坑 2：缓存和数据库不一致**

- **症状**：改了数据，读到的还是旧的。
- **根因**：写操作只更新了库，忘了删缓存。
- **修复**：Cache Aside 的"更新库 + 删缓存"要成对出现。

**坑 3：锁粒度太粗，并发低**

- **症状**：秒杀时接口响应慢，大量请求排队。
- **根因**：锁了整个"下单"流程，而不是只锁"扣库存"这一步。
- **修复**：锁粒度细化到"单个商品库存"，缩短锁持有时间。

## 本章小结

- 缓存 Cache Aside：写=更新库+删缓存；穿透/击穿/雪崩各有解法。
- 分布式锁核心：SET NX EX 抢锁 + TTL 防死锁 + Lua 校验释放防误删。
- Redisson 的看门狗解决"锁过期任务没做完"，可重入。

**它在开发链上的位置**：缓存是"读性能"的杠杆，分布式锁是"写一致性"的保障——秒杀、扣库存这类并发写场景，分布式锁是最后一道防线。
