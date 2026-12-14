# 第25章：分布式事务 Seata

> **场景**：用户下单，要同时做三件事——扣库存、扣余额、生成订单。这三件事分布在三个服务里。如果扣库存成功、扣余额失败，怎么办？答案是分布式事务。

## 场景引入

单体里，三件事在一个数据库里，一个 @Transactional 搞定，失败全回滚。微服务里，三件事在三个服务、三个数据库里，@Transactional 管不到别的服务了。

## 核心概念

### 单体事务 vs 分布式事务

**单体**：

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

### Seata：跨服务的「分布式事务协调者」

Seata 用 @GlobalTransactional 把跨服务的操作包成一个全局事务：

```java
@GlobalTransactional   // 全局事务
public void createOrder() {
    inventoryService.deduct();   // 扣库存（远程）
    accountService.deduct();     // 扣余额（远程）
    orderMapper.insert();        // 生成订单（本地）
}
// 任何一个失败，Seata 协调所有服务回滚
```

> 心智模型：Seata = 一个「跨服务的事务总管」，记录每一步，失败了通知所有服务「撤销」。

## 深入原理

### 为什么难（面试常问）

分布式事务难在「一致性」：网络可能超时、服务可能宕机，没法像单库那样简单加锁回滚。

### Seata 的 AT 模式（最常用）

Seata AT 模式通过「自动生成反向 SQL」实现回滚：

```
扣库存：执行 UPDATE stock SET count = count - 1
   → 记录「反向 SQL」：UPDATE stock SET count = count + 1（加回库存）
失败时 → 执行反向 SQL 回滚
```

### 全局事务流程

```
1. 发起方开启全局事务（@GlobalTransactional）
2. 各服务执行本地操作，并记录 undo log（反向 SQL）
3. 全部成功 → 提交
4. 任一失败 → Seata 通知各服务执行 undo log 回滚
```

## 常见坑与报错

### 坑 1：以为 @GlobalTransactional 能替代本地 @Transactional

两个都要：本地操作用 @Transactional（本地事务），跨服务的用 @GlobalTransactional（全局事务）包住。

### 坑 2：Seata 服务器没启动

@GlobalTransactional 需要 Seata Server 在跑（协调者），没启动会报错。

### 坑 3：分布式事务有性能代价

Seata 要记录 undo log、协调各服务，有性能开销。所以**不是所有跨服务操作都要分布式事务**，只有「必须强一致」的（钱、库存）才用。

### 坑 4：长事务

全局事务时间越长，锁和数据不一致风险越大。尽量让事务短、快。

## 灵魂拷问

1. 为什么单体的 @Transactional 管不到微服务？
2. @GlobalTransactional 是干嘛的？
3. Seata 的 AT 模式靠什么回滚？
4. 分布式事务为什么比单体难？
5. 是不是所有跨服务操作都要分布式事务？

## 本章小结

- 微服务跨库操作无法用单库事务。
- Seata @GlobalTransactional 协调全局事务，AT 模式自动生成反向 SQL 回滚。
- 分布式事务有代价，只用于「必须强一致」的场景。

## 练习

理解下单场景：扣库存、扣余额、生成订单跨三个服务，为什么需要 Seata，以及 AT 模式怎么回滚。

下一章 → [第 26 章：分库分表 ShardingSphere](/06-微服务架构/08-分库分表ShardingSphere)
