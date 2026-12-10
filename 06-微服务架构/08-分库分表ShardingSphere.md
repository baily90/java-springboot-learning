# 第26章：分库分表 ShardingSphere

## 引言

**场景**：电商订单表涨到几个亿行，单表查询越来越慢，一个数据库也扛不住了。怎么办？

## 26.1 分表：把一张大表拆成多张

核心思路：**按某个字段，把数据「路由」到不同的表/库**。比如按 `user_id` 取模：

```
order 表（几亿行）拆成 16 张：
order_0  ← user_id % 16 == 0 的订单
order_1  ← user_id % 16 == 1 的订单
...
order_15 ← user_id % 16 == 15 的订单
```

查「用户 10086 的订单」时，先算 10086 % 16 = 6，直接查 order_6，只扫 1/16 的数据，快 16 倍。

## 26.2 分库：数据分散到多个数据库

数据量再大，单库也扛不住，就把数据分散到多个数据库实例：

```
DB0：order_0 ~ order_7
DB1：order_8 ~ order_15
```

## 26.3 ShardingSphere：分库分表的「路由器」

ShardingSphere（Apache 顶级项目，主流）在应用和数据库之间加一层**分片路由**，对业务代码透明：

```yaml
# 分片规则：按 user_id 取模 16 分表
rules:
  sharding:
    tables:
      order:
        actualDataNodes: ds.order_$->{0..15}
        tableStrategy:
          standard:
            shardingColumn: user_id
            shardingAlgorithmName: mod16
```

你业务代码还是写 `select * from order where user_id = 10086`，ShardingSphere 自动帮你路由到正确的 order_6。

> 心智模型：ShardingSphere = 数据库的「智能分拣员」，你只当它是一张表，它自动把数据路由到正确的物理表。

## 灵魂拷问

1. 分表按什么字段拆？为什么选它？
2. 取模分表后，查单个用户快了多少倍？
3. ShardingSphere 对业务代码透明是什么意思？
4. 分表有什么代价（比如跨表查询）？

## 本章小结

- 分库分表：按字段（如 user_id）把数据路由到多个表/库。
- ShardingSphere 做透明分片路由，业务代码无感。

## 翻译练习（配合 labs）

labs/ch26-分库分表ShardingSphere/ 给了分片配置示例。

下一章 → [第 27 章：分布式锁与分布式 ID](/06-微服务架构/09-分布式锁与分布式ID)
