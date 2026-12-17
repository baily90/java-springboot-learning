# 第7章：依赖注入 IOC

## 场景引入

你的 `UserController` 要用 `UserService`，`UserService` 又要用 `UserMapper`（访问数据库）。如果每个类都自己 `new` 依赖，问题就来了：改一个构造参数要改一堆地方、想测试时换不了依赖、每个类各 new 一份浪费资源。

Spring 的解法是 **IOC + 依赖注入**——对象不由你 new，由容器统一创建和管理，你只"声明要谁"。这一章把 Spring 容器的机制讲透：**Bean 怎么创建、依赖怎么注入、循环依赖怎么解、作用域怎么定**。这是 Spring 的"心脏"，也是面试和排障的重灾区。

## 核心概念

### 一句话说清它解决什么问题

**IOC 解决"对象创建和依赖组装"的问题——把 new 对象的控制权从你手里交给容器，你只声明依赖，容器帮你注入。**

### 通俗理解

想象一个公司（容器）：以前每个员工自己招下属（自己 new），谁招的、招几个、换人怎么办，全乱套。现在改由人事部（IOC 容器）统一招人、统一分配——你要谁，报个名（声明依赖），人事部招好给你派过来（注入）。**控制权从"你自己招人"反转到"人事部招人"，这就是"控制反转"。**

### 深入原理（机制级）

#### 1. Bean 的生命周期

一个 Bean 从创建到销毁，要经过五个阶段：

```text
① 实例化（new 出对象）
   ↓
② 属性填充（依赖注入：给字段/setter 塞依赖）
   ↓
③ 初始化（@PostConstruct / InitializingBean.afterPropertiesSet）
   ↓
④ 使用
   ↓
⑤ 销毁（@PreDestroy / DisposableBean.destroy）
```

```java
@Component
public class UserService {
    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {   // ① 实例化 + ② 构造器注入
        this.userMapper = userMapper;
    }

    @PostConstruct
    public void init() {                           // ③ 初始化
        System.out.println("UserService 初始化完成");
    }

    @PreDestroy
    public void destroy() {                        // ⑤ 销毁
        System.out.println("UserService 销毁");
    }
}
```

关键机制：**"实例化"和"初始化"是两回事**。实例化只是 `new` 出对象（② 阶段之前），初始化是执行 `@PostConstruct`（③ 阶段）。区分这两个，是理解"循环依赖三级缓存"的前提（下面讲）。

#### 2. @Autowired 三种注入方式

| 方式 | 写法 | 优缺点 |
|------|------|--------|
| **构造器注入** | 构造方法参数 | ✅ 推荐：依赖不可变、明确、好测试 |
| **字段注入** | 直接 @Autowired 字段 | 简洁，但隐藏依赖、难测试 |
| **setter 注入** | setter 方法 | 可选依赖、可后期改 |

```java
// ✅ 构造器注入（推荐）
@Service
public class UserService {
    private final UserMapper userMapper;
    public UserService(UserMapper userMapper) {   // 构造器注入，final 保证不可变
        this.userMapper = userMapper;
    }
}

// ⚠️ 字段注入（不推荐，但常见）
@Service
public class UserService {
    @Autowired
    private UserMapper userMapper;   // 依赖被隐藏，测试时难注入 mock
}
```

为什么推荐构造器注入？三个理由：① 依赖用 `final` 保证不可变；② 依赖一目了然（看构造器就知道依赖谁）；③ 测试时能显式传 mock，不用反射。

#### 3. Bean 作用域

| 作用域 | 实例数 | 说明 |
|--------|--------|------|
| **singleton**（默认） | 整个容器一份 | 绝大多数 Bean |
| **prototype** | 每次获取新的一份 | 有状态的 Bean（少见） |
| **request** | 每个 HTTP 请求一份 | Web 场景 |
| **session** | 每个会话一份 | Web 场景 |

```java
@Component
@Scope("prototype")   // 每次注入都是新实例
public class ShoppingCart { }
```

关键机制：**默认是单例**——Spring 里绝大部分 Bean（Service、Mapper、Controller）都是单例，容器只创建一次，所有地方共享同一份。这就是为什么"在 Service 里存可变状态"会出并发问题（和 NestJS 的 DEFAULT 作用域一个道理）。

#### 4. 循环依赖与三级缓存（重点，面试必考）

**问题**：A 依赖 B，B 又依赖 A，怎么办？

```java
@Service
public class A {
    @Autowired private B b;   // A 依赖 B
}
@Service
public class B {
    @Autowired private A a;   // B 依赖 A
}
```

Spring 用**三级缓存**解决（仅限"单例 + 字段/setter 注入"）：

| 缓存 | 存什么 |
|------|--------|
| 一级缓存 `singletonObjects` | 完全初始化好的**成品** Bean |
| 二级缓存 `earlySingletonObjects` | 提前暴露的**半成品**（已 new 但没注入依赖） |
| 三级缓存 `singletonFactories` | 能生产半成品的**工厂**（ObjectFactory） |

解决过程：

```text
1. 创建 A：new A（半成品）→ 把 A 的工厂放进三级缓存 → 开始注入 A 的依赖 B
2. 创建 B：new B（半成品）→ 注入 B 的依赖 A
3. 注入 A 时：发现 A 正在创建中 → 从三级缓存拿 A 的工厂 → 得到 A 的半成品 → 塞给 B
4. B 完成（成品，进一级缓存）→ 注入回 A
5. A 完成（成品，进一级缓存）
```

关键机制：**三级缓存的核心是"提前暴露半成品"**——A 还没完全建好，但先把"半成品 A"的引用交出去，让 B 能先拿到 A，等 A 建好了再补全。这就是为什么**字段注入能解循环依赖，构造器注入不能**：构造器注入在"实例化阶段"就要依赖（new A 时就得有 B），而三级缓存的半成品是在"实例化之后"才暴露的，来不及。

所以：**构造器注入 + 循环依赖 = 启动直接报 `BeanCurrentlyInCreationException`**（这其实是好事，逼你暴露设计问题，而不是埋雷）。真拆不开时用 `@Lazy` 延迟注入。

#### 5. @Configuration 的 CGLIB 代理

```java
@Configuration
public class AppConfig {
    @Bean
    public DataSource dataSource() { return new DataSource(); }

    @Bean
    public UserMapper userMapper() {
        return new UserMapper(dataSource());   // 调用 dataSource() 拿的是单例吗？
    }
}
```

关键机制：`@Configuration` 类会被 **CGLIB 动态代理**。你写的 `dataSource()` 方法，实际调用时会被代理拦截——**如果容器里已经有 DataSource 单例了，就返回已有的，而不是 new 一个新的**。这就是为什么 `@Bean` 方法里互相调用，拿到的依然是单例。**没有这个代理，`dataSource()` 每次调用都会 new 一个新实例。**

### 行业最佳实践怎么用

- **一律用构造器注入**，字段注入只在"实在图省事"时用（但要知道代价）。
- **Bean 默认单例，别在 Service 里存可变状态**（并发会串）。
- **循环依赖是设计坏味道**：出现循环依赖，先想想是不是该抽个公共服务，而不是用 @Lazy 绕过。
- **@Configuration + @Bean 配第三方对象**，@Component 配你自己的类。

## 概念辨析

| 易混点 | 区别 |
|--------|------|
| **IOC vs DI** | IOC 是"思想"（控制权反转）；DI 是"手段"（怎么注入）。 |
| **实例化 vs 初始化** | 实例化 = new 出对象；初始化 = 执行 @PostConstruct。 |
| **构造器注入 vs 字段注入** | 构造器注入不可变、明确、能解不了循环依赖（报错）；字段注入简洁但隐藏依赖。 |
| **@Component vs @Service/@Repository/@Controller** | 都是 @Component 特化，语义分层；@Repository 额外做 DAO 异常翻译。 |

## 灵魂拷问

**Q1：为什么字段注入能解循环依赖，构造器注入不能？**

因为三级缓存的半成品是"实例化之后"才暴露的。字段注入是在"属性填充"阶段（实例化之后）才注入依赖，来得及用半成品；构造器注入在"实例化阶段"（new A 时）就要依赖 B，而这时 A 的半成品还没暴露，所以直接报 `BeanCurrentlyInCreationException`。**这其实是好事——构造器注入逼你在启动时就暴露循环依赖，而不是埋到运行时。**

**Q2：为什么 Bean 默认单例？**

因为绝大多数 Bean（Service、Mapper、Controller）都是无状态的，一份就够，共享能省内存、省创建开销。**只有真有"状态"的 Bean（如购物车）才需要 prototype，但实践中很少。**

**Q3：@Configuration 为什么要 CGLIB 代理？**

为了保证 `@Bean` 方法之间互相调用时，拿到的依然是**同一个单例**，而不是 new 一个新对象。没有代理，`dataSource()` 被调两次就产生两个实例，单例语义就破坏了。**代理的本质是"保证单例"。**

**Q4：循环依赖到底该不该解？**

不该用技术手段"硬解"（@Lazy）。循环依赖通常是设计问题——A 和 B 互相依赖，说明职责没拆清楚，应该抽出一个 C 让 A、B 都依赖它。**@Lazy 是"止血"，不是"治好"。**

## 最佳实践

**DO ✅**

- 构造器注入 + final 字段。
- Bean 默认单例，无状态设计。
- 用 @Configuration + @Bean 配第三方对象。

**DON'T ❌**

- 不要在单例 Service 里存可变状态。
- 不要用字段注入（除非图省事且知道代价）。
- 不要用 @Lazy 掩盖循环依赖（先抽公共服务）。

## 代码实战

电商项目：构造器注入 + 三层依赖链。

```java
// UserMapper.java —— 数据访问层
@Mapper
public interface UserMapper {
    User selectById(Long id);
}
```

```java
// UserService.java —— 业务层，构造器注入
@Service
public class UserService {
    private final UserMapper userMapper;      // final 保证不可变

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public User getUser(Long id) {
        return userMapper.selectById(id);
    }
}
```

```java
// UserController.java —— 控制层，构造器注入
@RestController
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users/{id}")
    public User getUser(@PathVariable Long id) {
        return userService.getUser(id);
    }
}
```

## 实操练习

1. 把用户系统改成构造器注入（如果之前是字段注入）。
2. 故意写一个 A↔B 循环依赖，观察字段注入和构造器注入分别什么表现。

**验收标准：**

- [ ] 项目能启动，接口能查用户
- [ ] 能画出 Bean 生命周期五阶段
- [ ] 字段注入的循环依赖能启动成功，构造器注入的循环依赖启动报错（能说出为什么）
- [ ] 能说清三级缓存三个 Map 各存什么

## 踩坑与排障

**坑 1：循环依赖启动报 `BeanCurrentlyInCreationException`**

- **症状**：启动报错，提示某个 Bean 正在创建中。
- **根因**：A、B 循环依赖，且用了构造器注入（或 prototype 作用域）。
- **修复**：先想设计——抽公共服务拆掉循环；真拆不开用 @Lazy 或改字段注入（但要知道这是妥协）。

**坑 2：注入的是 null / 依赖没注入成功**

- **症状**：运行时 `NullPointerException`，依赖是 null。
- **根因**：类没被 Spring 管理（忘了 @Service/@Component），或自己 `new` 了对象（new 出来的不走 DI）。
- **修复**：确认类有 @Service 等注解、在主类扫描包范围内；**不要自己 new 需要注入依赖的对象**。

**坑 3：单例 Service 里存状态导致串数据**

- **症状**：并发下用户 A 的数据被用户 B 覆盖。
- **根因**：单例 Service 里存了请求相关的可变状态。
- **修复**：Service 保持无状态；请求级数据用参数传递或 ThreadLocal（慎用）。

## 本章小结

- IOC = 控制权反转，Bean 由容器创建；DI = 依赖注入的手段。
- Bean 生命周期五阶段：实例化 → 属性填充 → 初始化 → 使用 → 销毁。
- 循环依赖靠三级缓存（提前暴露半成品）解决，但仅限单例 + 字段注入。
- 构造器注入是首选，循环依赖是设计坏味道。

**它在开发链上的位置**：IOC 容器是 Spring 一切的基础——后面的三层架构、AOP、事务、MyBatis 集成，全都建立在这个"统一创建和管理 Bean"的容器之上。
