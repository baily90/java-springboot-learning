# 第15章：分页搜索与 Excel 导入导出

> 后台管理系统「三件套」：列表分页、条件搜索、Excel 导入导出。这一节给用户列表全加上。

## 场景引入

用户系统数据多了之后：

- 用户列表要分页（一页 10 条，不能全查出来）
- 要能按名字、年龄搜索
- 老板要导出用户列表到 Excel，也能从 Excel 批量导入

这一节解决这三件事。

## 核心概念

### 分页返回结构

前端分页组件需要两个关键字段：**当前页数据 + 总条数**。统一返回：

```json
{
  "records": [...当前页数据...],
  "total": 100,       // 总条数
  "page": 1,          // 当前页
  "size": 10          // 每页条数
}
```

### EasyExcel 是什么

阿里开源的 Excel 读写库，内存占用低、API 简单。对照前端的 xlsx 库，只是后端直接生成/解析文件流。

## 前置准备：加依赖

```xml
<dependency>
    <groupId>com.alibaba</groupId>
    <artifactId>easyexcel</artifactId>
    <version>3.3.4</version>
</dependency>
```

## 手把手实操

### 第 1 步：分页 + 搜索接口

```java
@RestController
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) { this.userService = userService; }

    @GetMapping("/users/page")
    public Result<Page<User>> pageUsers(
            @RequestParam(defaultValue = "1") int page,      // 第几页
            @RequestParam(defaultValue = "10") int size,     // 每页条数
            @RequestParam(required = false) String name) {   // 搜索关键字（可选）
        return Result.ok(userService.pageUsers(page, size, name));
    }
}
```

Service 里：

```java
public Page<User> pageUsers(int page, int size, String name) {
    Page<User> pageParam = new Page<>(page, size);

    // 条件构造器：name 不为空才加模糊搜索
    LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
    wrapper.like(StringUtils.hasText(name), User::getName, name)
           .orderByDesc(User::getId);

    return userMapper.selectPage(pageParam, wrapper);
}
```

> 关键：wrapper.like(条件, 字段, 值) 的第一个参数是「条件」，为 true 才拼这个条件。这样 name 为空时自动不加搜索条件。

### 第 2 步：Excel 导出

```java
@GetMapping("/users/export")
public void exportUsers(HttpServletResponse response) throws IOException {
    List<User> users = userService.listUsers();

    // 设置响应头，告诉浏览器这是 Excel 下载
    response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    response.setCharacterEncoding("utf-8");
    response.setHeader("Content-Disposition", "attachment; filename=users.xlsx");

    // 一行导出
    EasyExcel.write(response.getOutputStream(), User.class)
        .sheet("用户列表")
        .doWrite(users);
}
```

### 第 3 步：Excel 导入

```java
@PostMapping("/users/import")
public Result<Integer> importUsers(@RequestParam("file") MultipartFile file) throws IOException {
    List<User> users = EasyExcel.read(file.getInputStream())
        .head(User.class)
        .sheet()
        .doReadSync();   // 读成 User 列表

    // 批量保存（实际项目要逐条校验 + 跳过错误行）
    int count = userService.batchSave(users);
    return Result.ok(count);
}
```

## 运行验证

```bash
# 分页 + 搜索
curl "http://localhost:8080/users/page?page=1&size=10&name=牛"
# 输出：{"code":0,"data":{"records":[...],"total":5,...}}

# Excel 导出：浏览器访问 /users/export，下载 users.xlsx
```

## 深入原理

### 分页为什么必须「总条数」

前端分页组件要算「共 N 页」，就必须知道总条数。MyBatis-Plus 的 selectPage 会执行两条 SQL：一条查数据，一条查总数（SELECT COUNT）。

### Excel 导入的坑：数据校验

Excel 导入的数据不可信，必须逐条校验：

- 每行字段格式对不对（年龄是数字吗）
- 重复数据怎么处理（跳过 or 报错）
- 某行错了，是全部失败还是跳过继续

生产项目通常「逐行校验，错误行记录原因，正确的导入」，而不是一行错全部失败。

### 大文件导入的性能

EasyExcel 支持流式读取，不会把整个 Excel 读进内存。但批量入库要分批（比如 1000 条一批），别一条条 insert。

## 常见坑与报错

### 坑 1：导出 Excel 打开乱码

response.setCharacterEncoding 要设，且文件名中文要 URL 编码。

### 坑 2：分页条件构造器的 like 用了 null 判断报错

like 的第一个参数要传「条件判断」，用 StringUtils.hasText(name) 判断，别直接传 name。

### 坑 3：导入的 Excel 字段对不上

Entity 字段名要和 Excel 表头一致，或用 @ExcelProperty 注解指定列。

### 坑 4：大 Excel 导入 OOM

别用 doReadSync 读超大文件，用 EasyExcel 的监听器（ReadListener）流式逐行读。

## 灵魂拷问

1. 分页返回给前端哪两个关键字段？
2. Wrapper 的 like 第一个参数（条件）有什么用？
3. Excel 导入为什么要逐行校验？某行错了怎么办？
4. 大 Excel 导入怎么避免内存溢出？
5. 批量入库为什么要分批？

## 本章小结

- 分页：Page + selectPage，返回 records + total。
- 搜索：LambdaQueryWrapper 条件拼装，条件为 false 自动跳过。
- Excel：EasyExcel 一行导出/导入。
- 导入要逐行校验 + 分批入库。

## 练习（配合 labs）

跑 labs/ch15-分页搜索与Excel导入导出/，看分页 + Excel 代码。

练习：给分页接口加一个 age 范围搜索（最小年龄 + 最大年龄）。

下一章 → [第 16 章：定时任务与操作日志](/04-业务通用能力/03-定时任务与操作日志)
