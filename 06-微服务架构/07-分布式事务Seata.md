# 第25章：分布式事务 Seata

## 引言

**场景**：用户下单，要同时做三件事——扣库存、扣余额、生成订单。这三件事分布在三个服务里。如果扣库存成功、扣余额失败，怎么办？

## 25.1 单体事务 vs 分布式事务

**单体**：三件事在一个数据库里，一个 `@Transactional` 搞定，失败全回滚。

```java
@Transactional   // 单体事务
public void createOrder() {
    deductStock();
    deductBalance();
    insertOrder();
    // 任何一步失败，全部回滚
}
```

**微服务**：三件事在三个服务、三个数据库里，`@Transactional` 管不到别的服务了。

```
订单服务 ──扣库存──→ 库存服务（数据库A）
    ├────扣余额──→ 账户服务（数据库B）
    └────生成订单→ 订单服务（数据库C）

扣库存成功了，扣余额失败，谁来回滚库存？
```

## 25.2 Seata：跨服务的「分布式事务协调者」

Seata（阿里开源，主流）用 `@GlobalTransactional` 把跨服务的操作包成一个全局事务：

```java
@GlobalTransactional   // 全局事务
public void createOrder() {
    inventoryService.deduct();   // 扣库存（远程）
    accountService.deduct();     // 扣余额（远程）
    orderMapper.insert();        // 生成订单（本地）
}
// 任何一个失败，Seata 协调所有服务回滚
```

> 心智模型：Seata = 一个「跨服务的事务总管」，记录每一步，失败了通知所有服务「撤销」。就像你分布式场景下需要的一个「总调度员」。

## 25.3 为什么难（面试常问）

分布式事务难在「一致性」：网络可能超时、服务可能宕机，没法像单库那样简单加锁回滚。Seata 的 AT 模式通过「自动生成反向 SQL」实现回滚（扣了库存就生成「加回库存」的 SQL）。

## 灵魂拷问

1. 为什么单体的 @Transactional 管不到微服务？
2. @GlobalTransactional 是干嘛的？
3. Seata 靠什么回滚？
4. 分布式事务为什么比单体难？

## 本章小结

- 微服务跨库操作无法用单库事务。
- Seata @GlobalTransactional 协调全局事务，AT 模式自动生成反向 SQL 回滚。

## 翻译练习（配合 labs）

labs/ch25-分布式事务Seata/ 给了 @GlobalTransactional 示例。

下一章 → [第 26 章：分库分表 ShardingSphere](/06-微服务架构/08-分库分表ShardingSphere)
