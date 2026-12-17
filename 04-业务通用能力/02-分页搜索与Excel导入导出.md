# 第15章：分页搜索与 Excel 导入导出

## 场景引入

用户列表有几十万条，一次全查出来，接口慢、内存爆、前端卡死。你要做分页、搜索。运营又要"把订单导出成 Excel"，订单有十万条，用错方法直接把服务器内存打爆。

这一章讲三件业务高频能力：**分页、搜索、Excel 导入导出**——尤其是 Excel 导出这个"大坑"。

## 核心概念

### 一句话说清它解决什么问题

**分页解决"数据量大不能全查"；搜索解决"按条件精准查"；Excel 解决"批量导入导出"（注意内存）。**

### 通俗理解

- 分页 = 书一页一页翻，不一次给你整本书。
- 搜索 = 按关键词、分类、时间过滤。
- Excel = 批量数据的"搬进搬出"，但要小心"一次搬太多会闪了腰"（内存）。

### 深入原理（机制级）

#### 1. 分页：MyBatis-Plus 分页

```java
// 分页查询：第 1 页，每页 10 条
Page<User> page = new Page<>(1, 10);
Page<User> result = userMapper.selectPage(page, qw);
```

关键机制：分页插件拦截 SQL，自动拼上 `LIMIT 0, 10`，并额外查一次 `COUNT(*)` 得到总条数。**分页的本质是"SQL 只查一页的数据"，不是"全查出来再截取"（后者内存会爆）。**

#### 2. 搜索：条件构造

```java
LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
qw.eq(name != null, User::getStatus, status)          // 条件为 true 才拼
  .like(keyword != null, User::getName, keyword)      // 模糊搜索
  .ge(startTime != null, User::getCreateTime, startTime);  // 时间范围

Page<User> result = userMapper.selectPage(page, qw);
```

关键机制：`eq(condition, ...)` 第一个参数是布尔条件——**条件为 true 才拼这个查询条件**。这样"空的关键词就不拼 like"，避免了写一堆 if-else。

#### 3. Excel 导出：为什么是个大坑

**坑的核心：一次性把十万条数据读进内存，会 OOM。**

用 Apache POI 的"用户模式"（`XSSFWorkbook`）导出，十万条数据全部在内存里构建 Excel，服务器内存直接爆。

**解法：用 EasyExcel 的流式写入**：

```java
// EasyExcel 流式导出：分批写，不一次全载入内存
try (ExcelWriter writer = EasyExcel.write(response.getOutputStream(), Order.class).build()) {
    WriteSheet sheet = EasyExcel.writerSheet("订单").build();
    // 分页查询，一页一页写，写一页释放一页
    for (int i = 1; ; i++) {
        List<Order> page = orderMapper.selectPage(new Page<>(i, 1000), null).getRecords();
        if (page.isEmpty()) break;
        writer.write(page, sheet);
    }
}
```

关键机制：**EasyExcel 底层用 SAX 流式解析 + 分批写入**，不像 POI 用户模式那样一次性把整个 Excel 载入内存。导出十万条，内存占用是常数级，而不是线性增长。**这是"能用 POI"和"能扛住十万条"的区别。**

#### 4. Excel 导入

```java
EasyExcel.read(file.getInputStream(), User.class, new UserListener())
    .sheet().doRead();
```

关键机制：**导入用监听器（Listener）逐行处理**，读一行处理一行，而不是全读进内存。同样是为了防大文件 OOM。

### 行业最佳实践怎么用

- **分页用插件（LIMIT），绝不"全查再截取"**。
- **搜索条件用 `condition` 参数，避免一堆 if-else**。
- **Excel 用 EasyExcel（流式），不用 POI 用户模式**——大数据量导出/导入，内存是命门。
- **导出接口设限**（限制最大导出条数），防止用户导 100 万条打爆服务器。

## 概念辨析

| 易混点 | 区别 |
|--------|------|
| **分页（LIMIT） vs 全查截取** | 前者 SQL 只查一页；后者全查进内存再截（会爆）。 |
| **POI 用户模式 vs EasyExcel** | POI 用户模式全载入内存；EasyExcel 流式分批（省内存）。 |
| **导入 vs 导出** | 导入逐行读（Listener）；导出分批写。 |

## 灵魂拷问

**Q1：为什么"全查出来再分页"是错的？**

因为数据量大时，全查会把几十万条数据读进内存，直接 OOM；而且传输、序列化都浪费。**分页的本质是"SQL 只查一页"，把数据的"筛选"交给数据库，而不是应用层。**

**Q2：为什么 Excel 导出十万条会 OOM？**

因为 POI 用户模式把整个 Excel 在内存里构建（每行、每个单元格都是对象），十万条 = 几百万个对象，内存爆。**EasyExcel 用流式分批写，写一页释放一页，内存占用常数级。**

**Q3：为什么搜索条件用 `eq(condition, ...)` 而不是 if-else？**

因为这样"条件是否生效"和"查询字段"写在一起，代码更清晰、更不易漏。**避免一堆 `if (keyword != null) qw.like(...)` 散落。**

**Q4：为什么导出接口要设"最大条数"限制？**

因为导出的数据量决定内存和耗时，用户导 100 万条会打爆服务器。**设上限（如最多 10 万条），超了提示分批导出。**

## 最佳实践

**DO ✅**

- 分页用插件 LIMIT；搜索用 condition 参数。
- Excel 用 EasyExcel（流式）；导出设条数上限。

**DON'T ❌**

- 不要全查再分页（OOM）。
- 不要 POI 用户模式导出大数据量。
- 不要导出接口不限条数。

## 代码实战

分页搜索 + EasyExcel 流式导出（见上）。

## 实操练习

1. 给用户列表做分页 + 关键词搜索。
2. 用 EasyExcel 实现订单导出（分页流式写）。

**验收标准：**

- [ ] 分页查询 SQL 带 LIMIT（不是全查）
- [ ] 搜索条件为空时不拼查询条件
- [ ] 导出十万条不 OOM（EasyExcel 流式）

## 踩坑与排障

**坑：导出 Excel 内存溢出（OOM）**

- **症状**：导出接口一调，服务器内存飙升，甚至崩溃。
- **根因**：用 POI 用户模式，十万条数据全载入内存。
- **修复**：改用 EasyExcel 流式分批写。

## 本章小结

- 分页用 LIMIT（SQL 层筛选），搜索用 condition 参数。
- Excel 用 EasyExcel 流式，避免 OOM。
- 导出设条数上限。

**它在开发链上的位置**：这三个是"业务通用能力"——几乎每个管理系统都要做，尤其 Excel 的流式处理是"能跑"和"能扛量"的分水岭。
