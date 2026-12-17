# 第6章：Spring Boot 起手与自动配置

## 场景引入

你写了一个 Spring Boot 项目，主类上就一个 `@SpringBootApplication`，pom 里加了个 `spring-boot-starter-web`，居然直接就能跑起来一个 Web 服务。而十年前用传统 Spring，光配置 XML、配置 DispatcherServlet、配置数据源就要写几百行。

**Spring Boot 到底替你做了什么？为什么几行代码就能跑？** 如果你只会"照着跑"而不懂背后的**自动配置机制**，一旦遇到"某个自动配置不生效""Bean 冲突""加了依赖没反应"这类问题，就只能干瞪眼。

## 核心概念

### 一句话说清它解决什么问题

**Spring Boot 解决"Spring 配置繁琐"的问题——靠「自动配置 + 约定优于配置」，把几百行 XML 压缩成一个注解。**

### 通俗理解

把传统 Spring 想象成"毛坯房"：水电、墙、门全要你自己装（写配置）。Spring Boot 是"精装房"：你一拎包入住，它已经按**最常见的默认方案**把什么都装好了——但只要你不满意，随时可以改掉默认（这就是"约定优于配置"，你可以覆盖约定）。

### 深入原理（机制级）

#### 1. @SpringBootApplication 其实是三个注解合体

```java
@SpringBootApplication
public class MallApplication {
    public static void main(String[] args) {
        SpringApplication.run(MallApplication.class, args);
    }
}
```

这个注解展开是三个：

```java
@SpringBootConfiguration   // ① 标记"这是个配置类"（本质就是 @Configuration）
@EnableAutoConfiguration   // ② 开启自动配置（核心）
@ComponentScan             // ③ 组件扫描：扫描当前包及子包，把 @Component/@Service 等注册成 Bean
```

三个各自干的事：

| 注解 | 作用 |
|------|------|
| `@SpringBootConfiguration` | 告诉 Spring"这个类是配置类" |
| `@EnableAutoConfiguration` | **开启自动配置**（下面细讲） |
| `@ComponentScan` | 扫描你写的 `@Service`、`@Controller` 等，注册成 Bean |

#### 2. 自动配置的机制：一个"自动装配清单"

`@EnableAutoConfiguration` 背后是一条链：

```text
@EnableAutoConfiguration
  → @Import(AutoConfigurationImportSelector.class)   // 导入一个"选择器"
      → 读取 META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
          → 得到几百个"自动配置类"的名单
              → 每个自动配置类上用 @ConditionalOnXxx 判断"要不要生效"
```

关键机制：Spring Boot 的 jar 包里，每个 starter（如 `spring-boot-starter-web`、`mybatis-spring-boot-starter`）都带一个 `AutoConfiguration.imports` 文件，里面列着"我这个 starter 提供哪些自动配置类"。Spring Boot 启动时把所有 starter 的清单合并，逐个加载。

#### 3. 条件注解：决定"这个自动配置到底生不生效"

自动配置类不会全部生效，而是靠**条件注解**按需启用：

| 条件注解 | 含义 |
|---------|------|
| `@ConditionalOnClass` | 类路径上**有**某个类才生效 |
| `@ConditionalOnMissingBean` | 容器里**没有**某个 Bean 才生效（不抢你手动配的） |
| `@ConditionalOnProperty` | 配置里有某个属性才生效 |
| `@ConditionalOnBean` | 容器里**有**某个 Bean 才生效 |

举个真实的例子——**数据源自动配置**：

```java
@Configuration
@ConditionalOnClass({ DataSource.class })              // 有 DataSource 类才配
@ConditionalOnMissingBean(DataSource.class)            // 你没手动配 DataSource 才自动配
public class DataSourceAutoConfiguration {
    // 自动创建数据源 Bean
}
```

翻译成人话：**"如果你引了 JDBC 的依赖（有 DataSource 类），而且你自己没配数据源（没有 DataSource Bean），那我就自动帮你配一个。"** 这就是"自动配置不抢你的活"的机制——`@ConditionalOnMissingBean` 保证你手动配了，自动配置就退让。

#### 4. 启动流程：SpringApplication.run 做了什么

```text
SpringApplication.run(...)
  1. 准备 Environment（读 application.yml、环境变量）
  2. 创建 ApplicationContext（IOC 容器）
  3. 刷新容器：
     - 加载自动配置类 + 组件扫描
     - 实例化所有 Bean（依赖注入）
  4. 启动内嵌 Tomcat
  5. 就绪，开始接收请求
```

关键机制：**内嵌 Tomcat 也是自动配置的功劳**——`spring-boot-starter-web` 里有 `ServletWebServerFactoryAutoConfiguration`，自动帮你把 Tomcat 配好、端口读 `server.port`。

### 行业最佳实践怎么用

- **依赖用 starter，别自己乱拼**：starter 就是"把一组相关依赖打包 + 提供自动配置"，用 `spring-boot-starter-xxx` 是标准做法。
- **要覆盖默认配置，用 `@ConditionalOnMissingBean` 的退让机制**：自己手动 `@Bean` 一个，自动配置就会让位，不需要去"关掉"自动配置。
- **排除不想要的自动配置**：`@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)`，而不是删依赖。
- **理解"约定优于配置"**：默认配置是为了"少写"，不是"锁死"——你随时能覆盖。

## 概念辨析

| 易混点 | 区别 |
|--------|------|
| **@SpringBootApplication vs @Configuration** | 前者 = 后者 + 自动配置 + 组件扫描，是"全家桶"。 |
| **自动配置 vs 组件扫描** | 自动配置加载"第三方 starter 提供的 Bean"；组件扫描注册"你自己写的 @Service/@Controller"。 |
| **@ConditionalOnMissingBean vs @ConditionalOnClass** | 前者看"容器里有没有 Bean"；后者看"类路径上有没有类"。 |

## 灵魂拷问

**Q1：为什么加了 `spring-boot-starter-web` 就能起 Web 服务，什么都不用配？**

因为 starter 带了三样东西：① 依赖（Tomcat、SpringMVC）② 自动配置类（`ServletWebServerFactoryAutoConfiguration` 配好 Tomcat、`DispatcherServletAutoConfiguration` 配好 DispatcherServlet）③ 默认配置（端口 8080 等）。**"零配置"的本质是"starter 把配置写好了，按条件自动启用"。**

**Q2：自动配置会不会"抢"走你手动配的 Bean？**

不会，因为自动配置类上都有 `@ConditionalOnMissingBean`——你手动 `@Bean` 了，它就检测到"已经有这个 Bean 了"，自动退让。**这是自动配置的核心安全机制：手动优先于自动。**

**Q3：为什么我加了某个依赖，自动配置却没生效？**

大概率是条件注解没满足——最常见的是 `@ConditionalOnClass` 没满足（依赖没真正引入，或版本冲突类名对不上）。**排查自动配置问题，第一件事是看它的条件注解，以及 `AutoConfiguration.imports` 里有没有它。**

**Q4：怎么知道"当前生效了哪些自动配置"？**

启动时加 `--debug` 参数（或 `debug: true`），日志里会打印"自动配置报告"——哪些生效了、哪些没生效、为什么没生效（条件没满足）。**这是排查自动配置问题的第一利器。**

## 最佳实践

**DO ✅**

- 依赖用官方 starter；要覆盖默认配置就自己 @Bean（利用 @ConditionalOnMissingBean 退让）。
- 排查自动配置问题先开 `--debug` 看报告。
- 排除自动配置用 `exclude`，不删依赖。

**DON'T ❌**

- 不要一上来就关自动配置（先理解它帮你做了什么）。
- 不要手动 @Bean 覆盖后又抱怨"配置没生效"（要理解优先级）。
- 不要把主类放在根包外（@ComponentScan 默认扫主类所在包，放错就扫不到 Bean）。

## 代码实战

电商项目起步：主类 + 一个接口 + 覆盖默认端口。

```java
// MallApplication.java
@SpringBootApplication
public class MallApplication {
    public static void main(String[] args) {
        SpringApplication.run(MallApplication.class, args);
    }
}
```

```java
// ProductController.java
@RestController
public class ProductController {
    @GetMapping("/products")
    public String list() {
        return "商品列表";
    }
}
```

```yaml
# application.yml —— 覆盖默认端口（约定优于配置）
server:
  port: 8081
```

## 实操练习

1. 用 Spring Initializr 建一个项目，跑通第一个接口。
2. 用 `--debug` 启动，在日志里找到"自动配置报告"，数一数生效了多少个自动配置类。
3. 手动 @Bean 一个 DataSource，验证自动配置的退让机制。

**验收标准：**

- [ ] `mvn spring-boot:run` 能启动，访问 `/products` 返回内容
- [ ] 能说出 @SpringBootApplication 的三个注解各干什么
- [ ] 能在 debug 日志里找到某个"没生效的自动配置"和它没生效的原因
- [ ] 改 `server.port` 能改端口（理解约定优于配置）

## 踩坑与排障

**坑 1：主类放在子包，结果扫描不到 Bean**

- **症状**：写了 @Service，启动不报错，但注入时 `NoSuchBeanDefinitionException`。
- **根因**：@ComponentScan 默认扫描"主类所在包及子包"，主类放在 `com.example.mall` 根包，但 @Service 在 `com.example.other` 包，扫不到。
- **修复**：主类放根包（`com.example`），或用 `@ComponentScan("com.example")` 显式指定扫描包。

**坑 2：加了依赖但自动配置没生效**

- **症状**：引了 mybatis starter，但 mapper 没被扫描，或数据源没配。
- **根因**：条件注解没满足（依赖没真正进来/版本不对），或自动配置被 `exclude` 了。
- **修复**：`--debug` 看自动配置报告，定位是"条件没满足"还是"被排除"。

## 本章小结

- @SpringBootApplication = 配置 + 自动配置 + 组件扫描 三合一。
- 自动配置 = 读 AutoConfiguration.imports 清单 + 条件注解按需启用 + @ConditionalOnMissingBean 不抢你的 Bean。
- 排查自动配置问题用 `--debug` 看报告。

**它在开发链上的位置**：这一章是 Spring Boot 的"地基"——后面的 IOC、三层架构、数据层，全都建立在这个自动装配起来的容器之上。
