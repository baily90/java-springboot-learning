# 第23章：Sentinel 限流熔断

## 引言

**场景**：双 11 秒杀，库存服务突然扛不住挂了。订单服务还在疯狂调库存，每次调用都超时，很快订单服务也被拖垮，接着商品、用户全挂——这叫**雪崩**。怎么防？

## 23.1 三个概念：限流、熔断、降级

| 概念 | 业务场景理解 |
|---|---|
| **限流** | 门口保安：每秒只放 100 个请求进去，多了排队/拒绝 |
| **熔断** | 保险丝：库存服务挂了，订单服务「断开」对它的调用，快速失败，不再傻等 |
| **降级** | 备用方案：库存查不到，返回兜底「库存紧张」，不让整个下单失败 |

## 23.2 雪崩是怎么发生的

```
库存服务挂 → 订单服务调库存超时 → 线程堆积 → 订单服务也挂
  → 商品服务调订单也超时 → 商品也挂 → ... → 全系统雪崩
```

熔断就是**切断这个连锁反应**：下游挂了，我立刻停止调它、快速返回，不让它的故障传染给我。

## 23.3 Sentinel：阿里开源的「守门员」

Sentinel（国内主流，Hystrix 已停维护）提供限流、熔断、降级：

```java
// 给某个方法加熔断保护
@SentinelResource(value = "deductStock", fallback = "deductStockFallback")
public boolean deductStock(Long goodsId) {
    // 调库存服务扣库存
    return inventoryClient.deduct(goodsId);
}

// 降级方法：扣库存失败时走这里
public boolean deductStockFallback(Long goodsId, Throwable e) {
    return false;   // 兜底：下单失败，提示库存紧张
}
```

限流规则在 Sentinel 控制台配置：比如 `deductStock` 接口 QPS 超过 100 就限流。

## 灵魂拷问

1. 限流、熔断、降级分别对应什么业务场景？
2. 雪崩是怎么发生的？
3. 熔断的核心思想是什么？
4. Sentinel 对照一个什么角色？

## 本章小结

- 限流（保安）、熔断（保险丝）、降级（备用方案）。
- 熔断切断故障连锁，防雪崩。
- Sentinel 是国内主流的限流熔断组件。

## 翻译练习（配合 labs）

labs/ch23-Sentinel限流熔断/ 给了 @SentinelResource 降级示例。

下一章 → [第 24 章：消息队列 RocketMQ](/06-微服务架构/06-消息队列RocketMQ)
