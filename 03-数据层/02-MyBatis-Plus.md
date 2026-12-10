# 第12章：MyBatis-Plus

## 引言

国内业务系统 90% 用 MyBatis-Plus 做 ORM。对照你熟的 Prisma：都是「把数据库表映射成对象，用方法操作」。

## 12.1 对照 Prisma

| Prisma | MyBatis-Plus |
|---|---|
| model / schema.prisma | Entity（@TableName） |
| prisma.user.findMany() | userMapper.selectList(...) |
| prisma.user.create() | userMapper.insert(...) |
| prisma.user.update() | userMapper.updateById(...) |
| prisma.user.delete() | userMapper.deleteById(...) |

## 12.2 Entity：数据库表 → 类

```java
import com.baomidou.mybatisplus.annotation.*;

@TableName("user")            // 映射到 user 表
public class User {
    @TableId(type = IdType.AUTO)   // 主键自增
    private Long id;

    private String name;
    private Integer age;
    // getter/setter 省略（或用 Lombok @Data）
}
```

## 12.3 Mapper：继承 BaseMapper，CRUD 不用写 SQL

```java
@Mapper
public interface UserMapper extends BaseMapper<User> {
    // 继承后自动获得：selectById/selectList/insert/updateById/deleteById...
}
```

神奇之处：**你一个 SQL 都不用写**，BaseMapper 提供了所有基础 CRUD。

## 12.4 查询：条件构造器 Wrapper

```java
// 查 id=1
User u = userMapper.selectById(1L);

// 查 name='牛马' 且 age>18
List<User> list = userMapper.selectList(
    new LambdaQueryWrapper<User>()
        .eq(User::getName, "牛马")
        .gt(User::getAge, 18)
);

// 插入
userMapper.insert(new User());

// 更新
userMapper.updateById(user);

// 删除
userMapper.deleteById(1L);
```

对照 Prisma：

```ts
prisma.user.findMany({ where: { name: '牛马', age: { gt: 18 } } })
```

`LambdaQueryWrapper` 就是「链式构造查询条件」，`.eq()` 等于、`.gt()` 大于、`.like()` 模糊匹配。

## 12.5 复杂 SQL 怎么办

基础 CRUD 用 BaseMapper，复杂查询（多表 JOIN、报表）用 `@Select` 注解写原生 SQL，或 XML 映射文件。业务系统里 80% 用 BaseMapper 就够。

## 灵魂拷问

1. Entity 上的 @TableName 干嘛的？
2. 继承 BaseMapper 后要写 SQL 吗？
3. LambdaQueryWrapper 的 eq/gt 分别是什么？
4. 对照 Prisma，BaseMapper 的 selectById 对应什么？

## 本章小结

- Entity（@TableName）映射表，Mapper 继承 BaseMapper 获得免费 CRUD。
- LambdaQueryWrapper 链式构造条件。
- 复杂 SQL 用 @Select 或 XML。

## 翻译练习（配合 labs）

labs/ch12-MyBatis-Plus/ 给了 Entity + Mapper，对照你的 Prisma schema。

下一章 → [第 13 章：Redis 缓存与分布式锁](/03-数据层/03-Redis缓存与分布式锁)
