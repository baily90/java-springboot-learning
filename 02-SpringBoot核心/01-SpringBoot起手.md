# 第6章：Spring Boot 起手与第一个接口

> 从这一章开始，我们用「**用户管理系统**」作为主线项目，逐章长肉。这一节先把项目骨架搭起来，跑通第一个接口。

## 场景引入

你要做一个「用户管理系统」，第一件事不是写业务，而是**先把项目跑起来、能响应一个 HTTP 请求**。这就像前端写项目前先 `npm create vite` 跑通 Hello World——确认环境、脚手架、启动链路都通，再往上堆功能。

这一节你会得到一个：

- 能启动的 Spring Boot 项目
- 一个返回 JSON 的 `/hello` 接口
- 一个能按路径参数返回数据的 `/users/{id}` 接口

## 前置准备

开始前确认三样东西（之前环境篇都装好了）：

| 项 | 检查命令 | 预期 |
|---|---|---|
| JDK 21 | `java -version` | openjdk 21 |
| Maven | `mvn -version` | 3.x（IDEA 内置也行） |
| 阿里云镜像 | `cat ~/.m2/settings.xml` | 有 mirror 配置 |

## 核心概念：Spring Boot 是什么

### 直觉理解

Spring Boot 是「**把 Spring 生态一键装配好的快速开发框架**」。你不用手动配置一堆 XML、不用自己装 Tomcat，引入一个 starter 依赖，它就自动帮你把 Web 服务、依赖注入、配置解析全都配好。

### 前端类比

| 前端你熟的 | Spring Boot |
|---|---|
| `create-react-app` / `nest new` | Spring Initializr（start.spring.io） |
| npm 依赖 | Maven 依赖（pom.xml） |
| Express / NestJS | Spring Boot |
| Node 内置服务器 | 内嵌 Tomcat |
| 入口 main.ts | `@SpringBootApplication` 的 main 方法 |

### 三个关键注解（这一节的核心）

```java
@SpringBootApplication      // ① 总开关：开启自动配置 + 组件扫描 + 配置类
public class UserSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserSystemApplication.class, args);  // ② 启动
    }
}
```

`@SpringBootApplication` 其实是三个注解的「合体」：

| 组成 | 作用 |
|---|---|
| `@Configuration` | 标记「这是一个配置类」 |
| `@EnableAutoConfiguration` | 开启自动配置（根据依赖自动装配，如引入了 web 就配好 Tomcat） |
| `@ComponentScan` | 扫描本包及子包下所有 `@Component` 等注解的类，注册成 Bean |

## 手把手实操：建项目 + 第一个接口

### 第 1 步：用 IDEA 建项目

1. IDEA 欢迎页 → **New Project**
2. 左侧选 **Spring Initializr**，填：

| 选项 | 填什么 |
|---|---|
| Language | Java |
| Type | Maven |
| Group | `com.example` |
| Artifact | `user-management-system` |
| Package name | `com.example.usermanage` |
| JDK | 21 |

3. **Next** → 选依赖：勾 **Spring Web** 和 **Lombok**（其余后面再加）
4. **Create**，等 IDEA 下载依赖、生成项目

### 第 2 步：看生成的项目结构

```
user-management-system/
├── pom.xml                          ← 依赖清单（下面详解）
└── src/
    ├── main/
    │   ├── java/com/example/usermanage/
    │   │   └── UserSystemApplication.java   ← 入口
    │   └── resources/
    │       └── application.properties      ← 配置文件（后面会改成 yml）
    └── test/java/.../
```

### 第 3 步：看懂 pom.xml

打开 pom.xml，重点看这几块：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project ...>
    <!-- 继承 Spring Boot 官方父工程，统一管理所有依赖的版本号 -->
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.4.0</version>
    </parent>

    <groupId>com.example</groupId>
    <artifactId>user-management-system</artifactId>
    <version>0.0.1-SNAPSHOT</version>

    <properties>
        <java.version>21</java.version>        <!-- 用 Java 21 编译 -->
    </properties>

    <dependencies>
        <!-- Web 启动器：内置 Tomcat + Spring MVC，做接口靠它 -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- Lombok：@Data 等注解自动生成 getter/setter -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>
```

**关键概念：starter（启动器）**——`spring-boot-starter-web` 这一个依赖，会连带引入 Tomcat、Spring MVC、JSON 序列化等一整套做 Web 需要的东西。starter 就是「一包全包」的依赖集合，省得你一个个手动配。

### 第 4 步：写第一个接口

在 `com.example.usermanage` 包下新建一个 `HelloController`：

```java
package com.example.usermanage;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController                        // ① 标记这是 REST 接口类，返回 JSON
public class HelloController {

    @GetMapping("/hello")             // ② 处理 GET /hello 请求
    public String hello() {
        return "Hello, 用户管理系统";
    }

    @GetMapping("/users/{id}")        // ③ 路径参数：{id} 是占位符
    public Map<String, Object> getUser(@PathVariable Long id) {
        return Map.of("id", id, "name", "牛马");   // 返回 Map，自动转 JSON
    }
}
```

逐行解释：

- `@RestController` = `@Controller` + `@ResponseBody`，意思是「这个类的方法返回值直接作为 HTTP 响应体（JSON），而不是跳页面」
- `@GetMapping("/hello")` 把 `GET /hello` 请求映射到 `hello()` 方法
- `@PathVariable Long id` 把 URL 里的 `{id}` 取出来、转成 `Long` 类型传给方法
- 返回 `Map`，Spring 自动用 Jackson 序列化成 JSON 字符串

## 运行验证

### 启动项目

点 IDEA 里 `UserSystemApplication` 类旁边的绿色 ▶，或点顶部工具栏的 Run 按钮。控制台会打印一堆日志，看到这一行就说明启动成功了：

```
Tomcat started on port 8080 (http) with context path ''
Started UserSystemApplication in 2.5 seconds
```

### 验证接口

浏览器打开（或终端 curl）：

```bash
curl http://localhost:8080/hello
# 输出：Hello, 用户管理系统

curl http://localhost:8080/users/123
# 输出：{"id":123,"name":"牛马"}
```

看到这些，说明「项目 → 启动 → 路由 → 返回 JSON」整条链路全通了。

## 深入原理：请求是怎么走到你方法的

一次 `GET /hello` 请求，背后经历了：

```
浏览器 → 内嵌 Tomcat(8080) → DispatcherServlet → HandlerMapping
        → 找到 @GetMapping("/hello") 的 hello() 方法 → 执行 → 返回值转 JSON → 响应
```

- **内嵌 Tomcat**：不用单独部署服务器，`main` 方法一跑，8080 端口就有服务了
- **DispatcherServlet**：Spring MVC 的「前台」，所有请求都先经过它，由它分发给对应的 Controller 方法
- **HandlerMapping**：把「URL → 方法」的映射关系登记起来，请求来了按 URL 找方法

## 常见坑与报错

### 坑 1：端口被占用

```
Web server failed to start. Port 8080 was already in use.
```

解决：换端口（application.properties 加 `server.port=8081`），或杀掉占用进程：

```bash
lsof -i:8080        # 找到 PID
kill -9 <PID>
```

### 坑 2：依赖下载慢 / 卡住

Maven 下载依赖慢，多半是没配阿里云镜像。确认 `~/.m2/settings.xml` 里有 mirror 配置（环境篇配过），IDEA 右侧 Maven 面板点刷新。

### 坑 3：`@RestController` 写成了 `@Controller`

`@Controller` 的方法返回字符串时，会当成「视图名」去找页面，导致 404 或报错。做接口一定要用 `@RestController`。

### 坑 4：找不到主类 / 启动报 NoClassDefFoundError

多半是 JDK 没选对。`File → Project Structure → Project SDK` 确认是 21。

## 灵魂拷问

1. `@SpringBootApplication` 是哪三个注解的合体？各自干嘛？
2. 内嵌 Tomcat 让你少做了什么？对照前端是什么？
3. `@RestController` 和 `@Controller` 的区别？
4. `spring-boot-starter-web` 这一个依赖，连带引入了哪些东西？
5. 一个 GET 请求从进来到返回，经过了哪几个环节？

## 本章小结

- Spring Initializr = Java 界的 create-react-app，一键生成项目骨架。
- `@SpringBootApplication` = 配置 + 自动配置 + 组件扫描，是启动总开关。
- `@RestController` + `@GetMapping` 就能写接口，返回对象自动转 JSON。
- 内嵌 Tomcat 让项目「main 一跑就能访问」，不用单独部署服务器。
- starter 是「一包全包」的依赖集合。

## 练习（配合 labs）

跑通本节的 labs：`labs/ch06-SpringBoot起手/` 里有完整的 `pom.xml` + 入口类 + HelloController。

练习：在 HelloController 里再加一个 `GET /users` 接口，返回一个用户列表（List），验证 JSON 数组返回。

下一章 → [第 7 章：依赖注入 IOC](/02-SpringBoot核心/02-依赖注入IOC)
