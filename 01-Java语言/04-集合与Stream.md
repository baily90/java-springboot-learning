# 第4章：集合与 Stream

## 场景引入

你要存一堆用户，遍历、过滤、分组、统计。用 List 还是 Set？ArrayList 还是 LinkedList？为什么 Stream 的链式调用能"一鼓作气"处理百万数据不卡？

这一章讲清集合的**底层结构**（为什么选它），以及 Stream 的**惰性求值**机制——这是 Java 里最常用的两样工具。

## 核心概念

### 一句话说清它解决什么问题

**集合解决"批量数据的存储和操作"；Stream 解决"数据的链式处理（过滤、映射、分组、统计）"。**

### 通俗理解

- 集合 = 各种"容器"：List 是有序列表、Set 是无序去重、Map 是键值对。
- Stream = 流水线：数据从一头流进去，经过过滤、加工、统计，从另一头流出结果。

### 深入原理（机制级）

#### 1. ArrayList vs LinkedList（底层结构决定性能）

| | ArrayList | LinkedList |
|--|----------|------------|
| 底层 | 数组 | 双向链表 |
| 随机访问（get(i)） | O(1)，快 | O(n)，慢 |
| 头尾增删 | 慢（要移动元素） | 快 |
| 适用 | 读多写少 | 频繁增删 |

关键机制：**ArrayList 底层是数组**，按索引访问 O(1)（直接算地址）；LinkedList 底层是链表，按索引访问要从头遍历 O(n)。**绝大多数场景用 ArrayList**——因为"按索引读"比"头尾增删"更常见。

#### 2. HashMap 底层

```java
Map<String, User> map = new HashMap<>();
map.put("user:1", user);      // 按 key 哈希，定位桶，存入
User u = map.get("user:1");   // 按 key 哈希，定位桶，取出 O(1)
```

关键机制：**HashMap 靠 hashCode 定位桶**（O(1) 查找）。这就是第 2 章讲的"重写 equals 必须重写 hashCode"的原因——hashCode 决定放哪个桶，hashCode 不一致就定位错桶、找不到。

#### 3. Stream：惰性求值

```java
List<User> adults = users.stream()
    .filter(u -> u.getAge() >= 18)          // 中间操作：惰性，不立即执行
    .sorted(Comparator.comparing(User::getAge))
    .collect(Collectors.toList());          // 终止操作：触发执行
```

关键机制：**Stream 分"中间操作"和"终止操作"**：

- **中间操作**（`filter`、`map`、`sorted`）：**惰性**，不立即执行，只记录"要做什么"。
- **终止操作**（`collect`、`forEach`、`count`）：**触发执行**，一次性把流水线跑完。

**没有终止操作，中间操作根本不执行**（这就是"惰性"）。好处是：数据可以"边流边处理"，不用一次性全部载入内存，百万数据也能高效处理。

```java
// 常用操作
users.stream().filter(u -> u.getAge() > 18)       // 过滤
              .map(User::getName)                  // 映射（只取名字）
              .distinct()                          // 去重
              .collect(Collectors.toList());       // 收集成 List

users.stream().collect(Collectors.groupingBy(User::getRole));  // 按角色分组
```

### 行业最佳实践怎么用

- **默认 ArrayList**（读多写少），别无脑用 LinkedList。
- **Stream 处理集合**（过滤/映射/分组/统计），别写一堆 for 循环 + if。
- **理解惰性求值**：中间操作不触发执行，终止操作才触发。
- **大集合用 Stream 流式处理**（边流边处理，不一次载入内存）。

## 概念辨析

| 易混点 | 区别 |
|--------|------|
| **List vs Set vs Map** | List 有序可重复；Set 无序去重；Map 键值对。 |
| **ArrayList vs LinkedList** | ArrayList 数组（随机访问快）；LinkedList 链表（增删快）。 |
| **中间操作 vs 终止操作** | 中间操作惰性（不执行）；终止操作触发（执行）。 |

## 灵魂拷问

**Q1：为什么 ArrayList 随机访问快，LinkedList 慢？**

因为 ArrayList 底层是数组，按索引直接算内存地址，O(1)；LinkedList 底层是链表，按索引要从头遍历到那个位置，O(n)。**底层结构决定操作复杂度，选集合 = 选合适的底层结构。**

**Q2：Stream 的"惰性求值"有什么好处？**

好处是**性能**：中间操作只是"记录"，不真的遍历数据。到终止操作才一次性流水线处理，数据"边流边处理"，避免每个中间操作都遍历一遍数据。**惰性 = 一次遍历完成所有操作。**

**Q3：为什么说"没有终止操作，Stream 不执行"？**

因为中间操作是惰性的，只记录"要做什么"，不真的执行。只有遇到终止操作（collect/forEach），流水线才被触发。**这是 Stream 的一个经典坑：写了 filter 但忘了 collect，啥也没发生。**

## 最佳实践

**DO ✅**

- 默认 ArrayList；Stream 处理集合。
- 用 groupingBy/map/filter 代替手写 for 循环。

**DON'T ❌**

- 不要无脑用 LinkedList（随机访问慢）。
- 不要写了中间操作忘了终止操作（不执行）。

## 代码实战

电商：用 Stream 统计商品。

```java
// 过滤 + 映射 + 分组
List<Product> products = productMapper.selectList(null);

// 价格 > 100 的商品名
List<String> names = products.stream()
    .filter(p -> p.getPrice().compareTo(new BigDecimal("100")) > 0)
    .map(Product::getName)
    .collect(Collectors.toList());

// 按分类分组
Map<Long, List<Product>> byCategory = products.stream()
    .collect(Collectors.groupingBy(Product::getCategoryId));
```

## 实操练习

1. 用 Stream 实现：过滤 + 映射 + 分组 + 统计。
2. 写一个只有中间操作没有终止操作的 Stream，观察"不执行"。

**验收标准：**

- [ ] 会用 filter/map/groupingBy 处理集合
- [ ] 能说清 ArrayList/LinkedList 底层区别和选择
- [ ] 能说清 Stream 惰性求值（中间操作 vs 终止操作）

## 踩坑与排障

**坑：Stream 只写了中间操作，没写终止操作**

- **症状**：写了 filter/map，但结果没变（没执行）。
- **根因**：中间操作惰性，没有终止操作不触发执行。
- **修复**：结尾加 collect/forEach 等终止操作。

## 本章小结

- 集合底层结构决定性能：ArrayList 数组（读快）、HashMap 哈希（O(1)）。
- Stream 惰性求值：中间操作不执行，终止操作触发，一次遍历完成。
- 用 Stream 代替 for 循环 + if。

**它在学习链上的位置**：集合和 Stream 是"数据操作"的核心——你每天处理列表、分组、统计，都靠它们。
