# labs —— 每章可运行示例

文档正文之外的独立代码目录。

## 两种 lab

### 1. Java 语言部分（第 1-5 章）：单文件

`ch00` ~ `ch05` 是 Java 语言基础，单文件可直接运行：

```bash
cd labs/ch02-Java语法速查
java Main.java        # Java 11+ 支持单文件直接运行
```

### 2. Spring Boot 部分（第 6 章起）：完整 Maven 项目

`user-management-system/` 是**主线项目「用户管理系统」的完整可运行版本**，覆盖第 2-4 章（第 6-16 节）的所有代码：

```
user-management-system/
├── pom.xml                    # 所有依赖（web/validation/aop/redis/mybatis-plus/mysql/jjwt/easyexcel/lombok）
├── schema.sql                 # 建库建表（含 RBAC 五张表）
└── src/main/java/com/example/usermanage/
    ├── UserSystemApplication.java    # 入口
    ├── entity/User.java             # 实体
    ├── dto/                         # 入参 DTO
    ├── mapper/UserMapper.java       # MyBatis-Plus Mapper
    ├── service/UserService.java     # 业务（含 Redis 缓存）
    ├── controller/                  # UserController + AuthController
    ├── common/                      # Result + 全局异常
    ├── config/                      # MyBatis-Plus 分页 + 拦截器
    ├── interceptor/                 # JWT 鉴权拦截器
    ├── util/JwtUtil.java            # JWT 工具
    ├── annotation/ + aspect/        # 操作日志 AOP
    └── job/CleanJob.java            # 定时任务
```

### 运行方式

```bash
# 1. 先建库建表
mysql -u root < schema.sql

# 2. 改 application.yml 里的 MySQL 密码

# 3. 用 IDEA 打开 user-management-system 目录，启动
#    或命令行：
cd user-management-system
mvn spring-boot:run
```

> 需要本机装好 MySQL 和 Redis，并在 application.yml 里配对连接信息。

## 目录对照

| 目录 | 对应章节 |
|---|---|
| ch00-环境准备 | 环境准备 |
| ch01-ch05 | 第 1 章 Java 语言（单文件） |
| user-management-system | 第 2-4 章主线项目（第 6-16 节） |
