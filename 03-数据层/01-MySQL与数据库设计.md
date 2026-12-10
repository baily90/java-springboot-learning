# 第11章：MySQL 与数据库设计

## 引言

业务系统的数据都存在 MySQL。你前端可能写过一点 SQL，这章把「表设计 + 常用 SQL + 索引 + 事务」补齐，够业务系统用。

## 11.1 表设计：字段 + 主键 + 索引

```sql
CREATE TABLE user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,   -- 主键，自增
    name VARCHAR(50) NOT NULL,              -- 非空
    age INT DEFAULT 0,
    email VARCHAR(100),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,  -- 创建时间
    INDEX idx_name (name)                   -- 索引：加速按 name 查询
);
```

设计要点：

- **主键**：每张表都有 `id`，自增或雪花 ID（第 27 章）
- **索引**：经常用来查询的字段加索引（name、phone 等），查得快但写入会慢一点点
- **时间字段**：`created_at` / `updated_at` 业务系统标配
- **逻辑删除**：加个 `deleted` 字段，删除改标记而不是真删（业务系统常做）

## 11.2 常用 SQL：增删改查

```sql
-- 查
SELECT * FROM user WHERE age > 18;
SELECT id, name FROM user WHERE name = '牛马' LIMIT 10;

-- 增
INSERT INTO user(name, age) VALUES('牛马', 30);

-- 改
UPDATE user SET age = 31 WHERE id = 1;

-- 删
DELETE FROM user WHERE id = 1;
```

## 11.3 连表查询 JOIN

```sql
-- 查订单 + 用户名
SELECT o.*, u.name
FROM orders o
LEFT JOIN user u ON o.user_id = u.id;
```

## 11.4 事务：一组操作要么全成功、要么全失败

```sql
START TRANSACTION;
UPDATE account SET balance = balance - 100 WHERE id = 1;   -- 扣款
UPDATE account SET balance = balance + 100 WHERE id = 2;   -- 加款
COMMIT;   -- 全成功才提交；任何一步出错就 ROLLBACK 回滚
```

事务的 ACID 是面试常考点：**原子性、一致性、隔离性、持久性**。业务系统里「转账」「下单扣库存」必须靠事务保证。

## 灵魂拷问

1. 主键、索引分别干嘛？
2. 为什么要有 created_at/updated_at？
3. 事务解决什么问题？ACID 是哪四个？
4. 什么时候加索引？索引有什么代价？

## 本章小结

- 表设计：主键 + 索引 + 时间字段 + 逻辑删除。
- CRUD + JOIN 是日常 SQL。
- 事务保证一组操作原子性。

## 翻译练习（配合 labs）

labs/ch11-MySQL与数据库设计/schema.sql 给了建表 + 常用 SQL。

下一章 → [第 12 章：MyBatis-Plus](/03-数据层/02-MyBatis-Plus)
