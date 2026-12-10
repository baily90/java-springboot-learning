# 第15章：分页搜索与 Excel 导入导出

## 引言

业务系统后台的「三件套」：列表分页、条件搜索、Excel 导入导出。几乎每个管理页面都要，这章一次搞定。

## 15.1 分页

MyBatis-Plus 分页插件，几行搞定：

```java
// 第 1 页，每页 10 条
Page<User> page = new Page<>(1, 10);

// 查询：名字模糊匹配「牛」
Page<User> result = userMapper.selectPage(
    page,
    new LambdaQueryWrapper<User>().like(User::getName, "牛")
);

result.getRecords();   // 当前页数据（对照 items）
result.getTotal();     // 总条数（对照 total）
result.getPages();     // 总页数
```

前端拿到 `{records, total}` 就能渲染分页表格——对照你前端分页组件的 `items + total`。

## 15.2 条件搜索

搜索就是「把表单条件转成 Wrapper」：

```java
LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
wrapper.like(name != null, User::getName, name)     // 名字模糊
       .eq(age != null, User::getAge, age)          // 年龄精确
       .ge(createdAt != null, User::getCreatedAt, startTime);  // 时间范围
```

注意 `like(条件, 字段, 值)` 的第一个参数：条件为 true 才拼这个查询——空表单就不加条件。

## 15.3 Excel 导入导出：EasyExcel

业务系统最爱的功能，用阿里开源的 **EasyExcel**（主流）：

```java
// 导出：list 直接写成 Excel
EasyExcel.write(response.getOutputStream(), User.class)
    .sheet("用户列表")
    .doWrite(userList);

// 导入：读 Excel 成 list
List<User> list = EasyExcel.read(inputStream)
    .head(User.class)
    .sheet()
    .doReadSync();
```

对照：就像前端的 `xlsx` 库，只是后端直接生成/解析文件流。

## 灵魂拷问

1. 分页返回给前端哪两个关键字段？
2. Wrapper 的 like 第一个参数（条件）有什么用？
3. EasyExcel 导出用哪个方法？
4. 对照前端，Excel 导入导出像什么库？

## 本章小结

- 分页：Page + selectPage，返回 records + total。
- 搜索：Wrapper 条件拼装，条件为 null 自动跳过。
- Excel：EasyExcel 一行导出/导入。

## 翻译练习（配合 labs）

labs/ch15-分页搜索与Excel导入导出/ 给了分页 + 导出的代码。

下一章 → [第 16 章：定时任务与操作日志](/04-业务通用能力/03-定时任务与操作日志)
