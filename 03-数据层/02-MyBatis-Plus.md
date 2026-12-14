# 第12章：MyBatis-Plus

> 国内业务系统 90% 用 MyBatis-Plus 做 ORM。这一节把上一章的内存版 Mapper 换成 MyBatis-Plus 真实现，用户系统从此能真正增删改查。

## 场景引入

上一节我们建了 MySQL 和 user 表，但 Service 里还在用 InMemoryUserMapper 假数据。现在要：

- 引入 MyBatis-Plus
- User 实体映射到 user 表
- Mapper 继承 BaseMapper，获得免费 CRUD
- 删掉内存版实现

## 核心概念：ORM

**ORM（Object-Relational Mapping）= 把数据库表映射成对象，用操作对象的方式操作数据库。**

| Prisma（你熟） | MyBatis-Plus |
|---|---|
| model | Entity（@TableName） |
| prisma.user.findMany() | userMapper.selectList(...) |
| prisma.user.create() | userMapper.insert(...) |
| prisma.user.update() | userMapper.updateById(...) |
| prisma.user.delete() | userMapper.deleteById(...) |

## 前置准备：加依赖

pom.xml 加（Spring Boot 3 用 boot3 版本的 starter）：

```xml
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
    <version>3.5.7</version>
</dependency>
```

> 注意：是 mybatis-plus-spring-boot3-starter（不是 boot），Spring Boot 3 必须用这个。

## 手把手实操

### 第 1 步：改造 Entity，映射到表

```java
package com.example.usermanage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("user")          // 映射到 user 表
public class User {

    @TableId(type = IdType.AUTO)   // 主键自增
    private Long id;

    private String name;
    private Integer age;
    private String email;
}
```

> 字段名默认驼峰转下划线：createdAt → created_at。所以 Entity 字段和表列名能对上就不用额外注解。

### 第 2 步：改造 Mapper，继承 BaseMapper

```java
package com.example.usermanage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.usermanage.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    // 继承 BaseMapper，自动获得：insert/deleteById/updateById/selectById/selectList 等
    // 一个 SQL 都不用写！
}
```

### 第 3 步：删掉内存版实现

删掉 InMemoryUserMapper。因为现在 UserMapper 继承 BaseMapper，MyBatis-Plus 会自动生成它的实现类，Service 里注入 UserMapper 就能用了，**Service 一行不用改**——这就是上一章「面向接口编程」的好处。

### 第 4 步：启动类加扫描（可选）

如果 Mapper 不在启动类同包下，需要在启动类加 @MapperScan：

```java
@SpringBootApplication
@MapperScan("com.example.usermanage.mapper")   // 扫描 Mapper 接口
public class UserSystemApplication { ... }
```

（如果 Mapper 已经用了 @Mapper 注解，可以不加 @MapperScan）

### 第 5 步：Service 里用 CRUD

```java
@Service
public class UserService {
    private final UserMapper userMapper;
    public UserService(UserMapper userMapper) { this.userMapper = userMapper; }

    public List<User> listUsers() {
        return userMapper.selectList(null);   // 查全部（null = 无条件）
    }

    public User getUser(Long id) {
        return userMapper.selectById(id);     // 按 id 查
    }

    public void createUser(User user) {
        userMapper.insert(user);              // 插入
    }

    public void updateUser(User user) {
        userMapper.updateById(user);          // 按 id 更新
    }

    public void deleteUser(Long id) {
        userMapper.deleteById(id);            // 按 id 删除
    }
}
```

## 运行验证

重启后访问：

```bash
curl http://localhost:8080/users
# 输出：数据库里真实的 user 数据（如果有）
```

如果表里没数据，先手动插一条：

```sql
INSERT INTO user(name, age, email) VALUES("牛马", 30, "a@b.com");
```

再访问 /users 就能看到真数据了。

## 深入原理

### 条件构造器：LambdaQueryWrapper

查全部用 selectList(null)，要按条件查就用条件构造器：

```java
// 查 name = 牛马 且 age > 18
LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
wrapper.eq(User::getName, "牛马")   // 等于
       .gt(User::getAge, 18);      // 大于
List<User> list = userMapper.selectList(wrapper);
```

常用条件方法：

| 方法 | 含义 | SQL |
|---|---|---|
| eq | 等于 | = |
| ne | 不等于 | != |
| gt / ge | 大于 / 大于等于 | > / >= |
| lt / le | 小于 / 小于等于 | < / <= |
| like | 模糊匹配 | LIKE |
| in | 在集合中 | IN |
| orderByDesc | 降序排序 | ORDER BY ... DESC |

> LambdaQueryWrapper 用 User::getName 这种「方法引用」指定字段，字段名写错了编译期就报错，比字符串安全。

### 分页插件

MyBatis-Plus 分页要配一个拦截器。建配置类：

```java
package com.example.usermanage.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor());  // 分页插件
        return interceptor;
    }
}
```

然后分页查询：

```java
Page<User> page = new Page<>(1, 10);      // 第 1 页，每页 10 条
Page<User> result = userMapper.selectPage(page, null);
result.getRecords();   // 当前页数据
result.getTotal();     // 总条数
```

### 逻辑删除

之前建表加了 deleted 字段。配合 @TableLogic 实现「删除改标记不真删」：

```java
@TableLogic
private Integer deleted;   // 加在 Entity 里
```

这样 deleteById 实际执行的是 UPDATE ... SET deleted=1，不是真删。查询时自动过滤 deleted=1 的记录。

### 复杂 SQL 怎么办

BaseMapper 覆盖了单表 CRUD，但多表 JOIN、复杂报表用不了。这时用 @Select 注解写原生 SQL，或 XML 映射文件：

```java
@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT * FROM user WHERE age > #{age}")
    List<User> findByAgeGreaterThan(int age);   // 自定义 SQL
}
```

## 常见坑与报错

### 坑 1：表名找不到（Table user doesn't exist 或 Unknown column）

Entity 没加 @TableName，或字段名和列名对不上。确认 @TableName 和驼峰映射。

### 坑 2：分页不生效

没配 PaginationInnerInterceptor 分页插件。

### 坑 3：依赖用错版本

Spring Boot 3 必须用 mybatis-plus-spring-boot3-starter，用老版本会报各种兼容错误。

### 坑 4：selectList 查不到逻辑删除的数据

正常，@TableLogic 会自动过滤已删除数据。要查已删除的得用自定义 SQL。

## 灵魂拷问

1. 继承 BaseMapper 后要写 SQL 吗？自动获得哪些方法？
2. LambdaQueryWrapper 的 eq/gt 分别是什么？为什么比字符串安全？
3. 分页要配什么？怎么拿当前页和总数？
4. 逻辑删除怎么实现？deleteById 实际执行什么？
5. 复杂 SQL（多表 JOIN）用什么写？

## 本章小结

- Entity（@TableName）映射表，Mapper 继承 BaseMapper 获得免费 CRUD。
- LambdaQueryWrapper 链式构造条件，方法引用指定字段。
- 分页要配 PaginationInnerInterceptor，用 Page 对象拿数据。
- @TableLogic 实现逻辑删除。
- 复杂 SQL 用 @Select 或 XML。

## 练习（配合 labs）

跑 labs/ch12-MyBatis-Plus/，看 Entity + Mapper 代码。

练习：给用户系统加一个「按名字模糊搜索 + 分页」的接口，用 LambdaQueryWrapper 和 Page 实现。

下一章 → [第 13 章：Redis 缓存与分布式锁](/03-数据层/03-Redis缓存与分布式锁)
