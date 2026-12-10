# 第6章：Spring Boot 起手与第一个接口

## 引言

从这里开始，类比对象换成 NestJS——你已经搭过它，所以 Spring Boot 起手对你几乎是一比一。

## 6.1 对照：nest new → Spring Initializr

```bash
# NestJS
nest new demo

# Spring Boot：去 start.spring.io 选依赖，下载 zip
# 或 IDE 里直接创建 Spring Boot 项目
```

生成的项目结构：

```
NestJS                          Spring Boot
├── package.json            →   pom.xml
├── src/main.ts             →   src/main/java/.../DemoApplication.java
├── app.module.ts           →   DemoApplication.java（@SpringBootApplication）
└── app.controller.ts       →   （自己建 Controller）
```

## 6.2 入口：@SpringBootApplication

```java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication        // 一键开启自动配置 + 组件扫描
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);   // 启动
    }
}
```

对照 NestJS 的 main.ts：

```ts
async function bootstrap() {
  await NestFactory.create(AppModule);
}
```

`@SpringBootApplication` 是「组合注解」，相当于同时开启了：自动配置 + 组件扫描 + 配置类。**一句话：它让 Spring Boot 自己找齐所有组件、自动装配。**

## 6.3 第一个接口：@RestController + @GetMapping

```java
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "Hello Spring Boot";   // 自动转 JSON 字符串
    }

    @GetMapping("/users/{id}")
    public Map<String, Object> getUser(@PathVariable Long id) {
        return Map.of("id", id);
    }
}
```

对照 NestJS：

```ts
@Controller()
export class HelloController {
  @Get('/hello')
  hello() { return 'Hello Nest'; }
}
```

| NestJS | Spring Boot |
|---|---|
| @Controller() | @RestController |
| @Get()/@Post() | @GetMapping/@PostMapping |
| @Param() | @PathVariable |
| @Body() | @RequestBody |
| @Query() | @RequestParam |

## 6.4 内嵌 Tomcat：不用单独部署服务器

NestJS 跑在 Node 上，Spring Boot 内置了 Tomcat——你 `main` 方法一跑，8080 端口就起了一个 HTTP 服务，不用像老 Java 那样把 war 包丢进独立 Tomcat。对照：就像 Next.js 内置了 Node 服务器。

## 灵魂拷问

1. `@SpringBootApplication` 同时开启了几件事？
2. `@RestController` + `@GetMapping` 对照 NestJS 的什么？
3. 内嵌 Tomcat 让你少做了什么？
4. 依赖怎么加？starter 是什么？

## 本章小结

- Spring Initializr = nest new；pom.xml = package.json。
- @SpringBootApplication 一键启动，内嵌 Tomcat 直接跑 8080。
- @RestController/@GetMapping 对照 NestJS 的 Controller/Get。

## 翻译练习（配合 labs）

labs/ch06-SpringBoot起手/ 给了完整文件，用 Spring Initializr 建项目（选 Web 依赖）后粘进去，跑起来访问 /hello。

下一章 → [第 7 章：依赖注入 IOC](/02-SpringBoot核心/02-依赖注入IOC)
