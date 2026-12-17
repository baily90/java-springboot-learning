# 第12章：MyBatis-Plus

## 场景引入

用原生 MyBatis 写 CRUD：每个表都要手写 XML、手写 insert/select/update/delete 四条 SQL，十张表就是四十条 SQL，全是重复劳动。更烦的是，改个字段名，XML 里的 SQL 全要跟着改。

MyBatis-Plus 就是来消灭这些重复的：**单表 CRUD 不用写 SQL，复杂的查询用条件构造器拼**。这一章讲清 MyBatis 的机制，以及 MyBatis-Plus 怎么让你少写 90% 的代码。

## 核心概念

### 一句话说清它解决什么问题

**MyBatis-Plus 解决"单表 CRUD 重复劳动"的问题——在 MyBatis 之上提供通用 CRUD 和条件构造器，让你不用写 SQL 也能查。**

### 通俗理解

MyBatis 是"手写 SQL 的精细工具"（想怎么写就怎么写，但要自己写）。MyBatis-Plus 是"在这工具上加了个自动挡"——单表增删改查它帮你写好了，你只管调用；真遇到复杂查询，还能切回手写 SQL。

### 深入原理（机制级）

#### 1. MyBatis 的执行流程

MyBatis 底层是 JDBC 的封装，一条查询要经过：

```text
SqlSession（会话）
  → Executor（执行器：缓存、事务）
      → StatementHandler（构造 SQL、设置参数）
          → JDBC PreparedStatement（真正执行）
              → ResultSetHandler（结果映射成对象）
```

关键机制：MyBatis 的核心是 **"SQL 和对象的映射"**——你把 SQL 写在 XML 或注解里，MyBatis 负责"参数塞进去、结果映射出来"，你不用手写 JDBC 那套繁琐代码。

#### 2. MyBatis 的一级/二级缓存

| 缓存 | 作用域 | 默认 |
|------|--------|------|
| **一级缓存** | SqlSession 级（一次会话） | 默认开启 |
| **二级缓存** | Mapper 级（跨会话） | 默认关闭，需配置 |

关键机制：一级缓存在**同一个 SqlSession** 内，查过的数据会缓存——所以同一个事务里两次查同一个 id，第二次不查库。但**缓存会带来脏读风险**（别的线程改了数据，你读到的是旧缓存），这也是为什么二级缓存默认关闭、生产慎用。

#### 3. MyBatis-Plus 的通用 CRUD

MyBatis-Plus 提供 `BaseMapper`，单表 CRUD 全不用写：

```java
@Mapper
public interface UserMapper extends BaseMapper<User> {
    // 什么都不用写，就拥有了 insert/selectById/updateById/deleteById 等方法
}
```

```java
// 使用
userMapper.selectById(1L);                        // 按 id 查
userMapper.selectList(null);                      // 查全部
userMapper.insert(user);                          // 插入
userMapper.updateById(user);                      // 按 id 更新
```

#### 4. 条件构造器 Wrapper

复杂查询用 `QueryWrapper` 或 `LambdaQueryWrapper`（类型安全）：

```java
// LambdaQueryWrapper：字段用方法引用，改字段名编译期就报错
LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
qw.eq(User::getStatus, 1)                 // status = 1
  .like(User::getName, "张")              // name LIKE '%张%'
  .gt(User::getAge, 18)                   // age > 18
  .orderByDesc(User::getCreateTime);      // 按创建时间倒序

List<User> users = userMapper.selectList(qw);
```

关键机制：`LambdaQueryWrapper` 用 **方法引用**（`User::getName`）而不是字符串字段名——这样**改字段名时编译期就报错**，不会出现"SQL 里字段名写错了运行时才炸"。

#### 5. 分页插件

MyBatis-Plus 的分页要配插件才能生效：

```java
@Configuration
public class MybatisPlusConfig {
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor());
        return interceptor;
    }
}
```

```java
Page<User> page = new Page<>(1, 10);      // 第 1 页，每页 10 条
Page<User> result = userMapper.selectPage(page, null);
```

### 行业最佳实践怎么用

- **单表 CRUD 用 BaseMapper，复杂查询才写 SQL**——别为了"显示技术"手写一堆单表 SQL。
- **条件构造器用 LambdaQueryWrapper**（类型安全，改字段编译期报错）。
- **二级缓存慎用**：缓存脏读风险大，生产通常靠 Redis 缓存而不是 MyBatis 二级缓存。
- **分页记得配插件**，否则分页不生效。

## 概念辨析

| 易混点 | 区别 |
|--------|------|
| **MyBatis vs MyBatis-Plus** | MyBatis 是手写 SQL 的 ORM；MyBatis-Plus 是它的增强（通用 CRUD + 条件构造器）。 |
| **QueryWrapper vs LambdaQueryWrapper** | 前者用字符串字段名；后者用方法引用（类型安全）。 |
| **一级缓存 vs 二级缓存** | 一级 SqlSession 级（默认开）；二级 Mapper 级（默认关，慎用）。 |

## 灵魂拷问

**Q1：MyBatis-Plus 都帮我写好了，还要会手写 SQL 吗？**

要。MyBatis-Plus 的通用 CRUD 只能覆盖**单表**场景；多表 join、复杂统计、性能优化的 SQL，还是要手写（XML 或注解）。**MyBatis-Plus 是"省掉 90% 的重复"，不是"替代 SQL 能力"。**

**Q2：为什么二级缓存默认关闭、生产慎用？**

因为缓存会带来**脏读**——线程 A 查了数据缓存在二级缓存，线程 B 改了数据库，线程 A 再查拿到的还是旧缓存。**跨会话的缓存一致性很难保证，所以生产通常用 Redis 做缓存（可控、可失效），而不是 MyBatis 二级缓存。**

**Q3：LambdaQueryWrapper 为什么比 QueryWrapper 好？**

因为字段用方法引用（`User::getName`），改字段名时编译器直接报错；而 QueryWrapper 用字符串（`"name"`），字段名写错了只有运行时执行 SQL 才炸。**类型安全 = 把错误从运行时提前到编译期。**

**Q4：为什么分页要单独配插件？**

因为 MyBatis-Plus 的通用 CRUD 不知道"分页"要拦截哪些 SQL。分页插件是一个拦截器，截获查询 SQL，自动拼上 `LIMIT` 和查总数的逻辑。**不配插件，`selectPage` 不会真正分页。**

## 最佳实践

**DO ✅**

- 单表用 BaseMapper，复杂查询手写 SQL。
- 条件构造器用 LambdaQueryWrapper。
- 分页配插件，二级缓存慎用。

**DON'T ❌**

- 不要为了显示技术手写单表 CRUD。
- 不要用 QueryWrapper 拼字符串字段名（容易写错）。
- 不要依赖二级缓存保证一致性。

## 代码实战

电商商品模块：MyBatis-Plus 完整使用。

```java
// Product.java —— 实体（@TableName 对应表）
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private BigDecimal price;
    private Long categoryId;
    // getter/setter
}
```

```java
// ProductMapper.java —— 继承 BaseMapper，单表 CRUD 全有
@Mapper
public interface ProductMapper extends BaseMapper<Product> {}
```

```java
// ProductService.java —— 条件构造器查询
@Service
public class ProductService {
    private final ProductMapper productMapper;

    public List<Product> listByCategory(Long categoryId, String keyword) {
        LambdaQueryWrapper<Product> qw = new LambdaQueryWrapper<>();
        qw.eq(categoryId != null, Product::getCategoryId, categoryId)  // 条件为 true 才拼接
          .like(keyword != null, Product::getName, keyword);
        return productMapper.selectList(qw);
    }

    public Page<Product> page(int pageNum, int pageSize) {
        return productMapper.selectPage(new Page<>(pageNum, pageSize), null);
    }
}
```

## 实操练习

1. 给商品模块接入 MyBatis-Plus，实现单表 CRUD。
2. 用 LambdaQueryWrapper 实现按分类 + 关键词查询。
3. 配分页插件，实现分页查询。

**验收标准：**

- [ ] 单表 CRUD 不用写 SQL 就能用
- [ ] 条件查询用 LambdaQueryWrapper，字段用方法引用
- [ ] 分页查询真正返回分页结果（不是全量数据）

## 踩坑与排障

**坑 1：分页不生效，查出来是全量**

- **症状**：调 selectPage，结果返回所有数据。
- **根因**：没配 PaginationInnerInterceptor 插件。
- **修复**：配 MybatisPlusInterceptor + PaginationInnerInterceptor。

**坑 2：改字段名后 SQL 报错，但编译不报**

- **症状**：数据库报"字段不存在"，但代码编译通过。
- **根因**：用了 QueryWrapper 拼字符串字段名。
- **修复**：改用 LambdaQueryWrapper（方法引用，编译期就能发现字段名错了）。

**坑 3：MyBatis 一级缓存导致脏读**

- **症状**：同一事务里查到的数据和数据库不一致。
- **根因**：一级缓存（SqlSession 级）缓存了旧数据。
- **修复**：理解一级缓存作用域；需要最新数据时清理缓存或重新查询。

## 本章小结

- MyBatis 是手写 SQL 的 ORM；MyBatis-Plus 提供通用 CRUD + 条件构造器。
- LambdaQueryWrapper 类型安全，改字段编译期报错。
- 分页要配插件；二级缓存慎用（脏读风险）。

**它在开发链上的位置**：数据层用 MyBatis-Plus 后，单表 CRUD 几乎零代码，你把精力花在复杂查询和业务逻辑上。
