# 第11章：MySQL 与数据库设计

> 从这一章起进入数据层。用户系统要真正存数据，第一件事是建数据库、建表、让 Spring 连上 MySQL。

## 场景引入

前面用户系统的数据是「内存版」假数据，重启就没了。现在要：

- 装一个 MySQL
- 建一个 user 表
- 让 Spring Boot 连上它

这一节先搞定「数据库 + 表 + 连接」，下一节再用 MyBatis-Plus 做真正的增删改查。

## 前置准备：装 MySQL

macOS 用 Homebrew 装：

```bash
brew install mysql
brew services start mysql   # 启动 MySQL 服务（开机自启）
mysql -u root               # 登录（默认 root 无密码）
```

Windows 去 mysql.com 下载安装包。装好后用 MySQL Workbench 或命令行操作。

## 核心概念

### 数据库、表、字段、行

| 概念 | 说明 | 前端类比 |
|---|---|---|
| 数据库（database） | 一组表的集合 | 一个项目 |
| 表（table） | 存一类数据的结构 | 一个 TS 接口 |
| 字段（column） | 表的一列 | 接口的一个属性 |
| 行（row） | 一条记录 | 一个对象实例 |

### 主键、索引、时间字段

- **主键（PRIMARY KEY）**：每行唯一标识，通常用自增 id
- **索引（INDEX）**：加速查询的字段，查得多就加索引
- **时间字段**：created_at / updated_at，业务系统标配
- **逻辑删除**：deleted 标记，删除改标记不真删

## 手把手实操

### 第 1 步：建数据库和表

登录 MySQL 执行：

```sql
-- 建库
CREATE DATABASE user_system DEFAULT CHARACTER SET utf8mb4;
USE user_system;

-- 建 user 表
CREATE TABLE user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,   -- 主键，自增
    name VARCHAR(50) NOT NULL,              -- 姓名，非空
    age INT DEFAULT 0,                      -- 年龄
    email VARCHAR(100),                     -- 邮箱
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,   -- 创建时间
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, -- 更新时间
    deleted TINYINT DEFAULT 0,              -- 逻辑删除：0 未删，1 已删
    INDEX idx_name (name)                   -- 给 name 加索引
);
```

字段设计要点：

- 主键 id 自增，每张表都有
- name 加索引（因为要按名字搜索）
- created_at / updated_at 业务系统标配
- deleted 逻辑删除标记

### 第 2 步：Spring 连 MySQL

pom.xml 加两个依赖：

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-jdbc</artifactId>
</dependency>
```

application.yml 加数据源配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/user_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: ""          # 你的 MySQL 密码，没设就空
    driver-class-name: com.mysql.cj.jdbc.Driver
```

> url 里的参数：useUnicode + characterEncoding=utf8 防中文乱码，serverTimezone 指定时区（国内用 Asia/Shanghai）。

## 运行验证

启动 Spring Boot，如果不报错（能连上数据库），说明连接成功。可以临时在 Service 里用 JdbcTemplate 查一下验证：

```java
@Service
public class DbCheckService {
    private final JdbcTemplate jdbcTemplate;
    public DbCheckService(JdbcTemplate jdbcTemplate) { this.jdbcTemplate = jdbcTemplate; }

    public int countUsers() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM user", Integer.class);
    }
}
```

能查到数字，说明「Spring → MySQL → 表」链路全通。

## 深入原理

### 索引为什么快

没索引时，查 name=张三 要全表扫描（一行行看）。加了索引，MySQL 用 B+ 树结构，能快速定位，复杂度从 O(n) 降到 O(log n)。

代价：索引会占空间，且写入（增删改）时要同时维护索引，会慢一点点。所以「查得多才加索引，别每列都加」。

### 事务：ACID

事务保证「一组操作要么全成功、要么全失败」。面试必考的 ACID：

| 特性 | 含义 |
|---|---|
| 原子性（Atomicity） | 一组操作不可分割 |
| 一致性（Consistency） | 事务前后数据都符合规则 |
| 隔离性（Isolation） | 并发事务互不干扰 |
| 持久性（Durability） | 提交后永久保存 |

业务里「转账」「下单扣库存」必须靠事务保证。

### 常用 SQL 速查

```sql
-- 增
INSERT INTO user(name, age, email) VALUES("牛马", 30, "a@b.com");

-- 查
SELECT * FROM user WHERE age > 18;
SELECT id, name FROM user WHERE name = "牛马" LIMIT 10;

-- 改
UPDATE user SET age = 31 WHERE id = 1;

-- 删（物理删除，一般不这么干，用逻辑删除）
DELETE FROM user WHERE id = 1;

-- 逻辑删除（推荐）
UPDATE user SET deleted = 1 WHERE id = 1;
```

## 常见坑与报错

### 坑 1：连接失败 Access denied for user

用户名或密码错。确认 application.yml 里的 username/password 和 MySQL 实际一致。

### 坑 2：中文乱码

url 里没加 characterEncoding=utf8，或建库时字符集不是 utf8mb4。

### 坑 3：时区错误 server time zone value

url 里没加 serverTimezone=Asia/Shanghai。

### 坑 4：表名和关键字冲突

user 在 MySQL 里不算保留字，但有些表名（如 order）是关键字。建表时加反引号 `order`，或换个表名。

## 灵魂拷问

1. 主键、索引分别干嘛？什么时候加索引？
2. 为什么要有 created_at / updated_at？
3. 逻辑删除和物理删除的区别？为什么业务系统用逻辑删除？
4. 事务的 ACID 是哪四个？什么场景必须用事务？
5. 索引有什么代价？

## 本章小结

- 建表：主键 + 索引 + 时间字段 + 逻辑删除标记。
- Spring 连 MySQL：加 mysql-connector-j 依赖 + datasource 配置。
- 索引加速查询但有维护代价，查得多才加。
- 事务保证一组操作原子性，ACID 是面试重点。

## 练习（配合 labs）

跑 labs/ch11-MySQL与数据库设计/schema.sql，建库建表。

练习：给 user 表加一个 phone 字段，并建唯一索引（一个手机号只能注册一次）。

下一章 → [第 12 章：MyBatis-Plus](/03-数据层/02-MyBatis-Plus)
