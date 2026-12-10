# 第7章：依赖注入 IOC

## 引言

这是 Spring 的**心脏**，也是最难懂的一块——但你有 NestJS 打底，它你已经见过了。这章把它彻底讲透。

## 7.1 对照：NestJS 的依赖注入，你早就写过

```ts
// NestJS
@Injectable()
export class UserService {
  list() { return []; }
}

@Controller()
export class UserController {
  constructor(private userService: UserService) {}   // 构造器注入
}
```

Java 版：

```java
// Java + Spring
@Service
public class UserService {
    public List<User> list() { return List.of(); }
}

@RestController
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {   // 构造器注入（推荐）
        this.userService = userService;
    }
}
```

| NestJS | Spring |
|---|---|
| @Injectable() | @Service / @Component |
| providers | Bean |
| constructor 注入 | 构造器注入 |
| 模块容器 | IOC 容器 |

## 7.2 IOC 到底是什么

**IOC（控制反转）= 你不用自己 new 对象，容器帮你 new 好并「注入」给你。**

不用 IOC 时（自己 new）：

```java
// 你手动创建依赖
UserService service = new UserService();
UserController controller = new UserController(service);
```

用 IOC 时（Spring 自动）：

```java
// 你只声明「我要一个 UserService」，Spring 自动 new 好塞给你
@RestController
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) { ... }
}
```

> 心智模型：IOC 容器 = 一个「对象工厂 + 自动装配器」。你声明要什么（构造器参数），它从容器里找到对应的 Bean 塞给你。对照 React Context：子组件声明 `useContext()`，Provider 提供值。

## 7.3 Bean：容器管理的对象

凡是加了 `@Service`、`@Component`、`@RestController` 等注解的类，Spring 启动时会扫描到、实例化、存进容器——这些被容器管理的对象叫 **Bean**。

```java
@Service          // 这个类会被 Spring 实例化成 Bean
public class UserService { ... }
```

## 7.4 两种注入方式：构造器注入 vs 字段注入

```java
// 方式一：构造器注入（推荐，依赖不可变、易测试）
@RestController
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) { this.userService = userService; }
}

// 方式二：字段注入（@Autowired，老代码常见，面试要认识）
@RestController
public class UserController {
    @Autowired
    private UserService userService;
}
```

**推荐构造器注入**，这也是 Spring 官方建议、NestJS 默认的做法。

## 灵魂拷问

1. IOC 的「反转」指的是什么反转了？
2. Bean 是什么？哪些注解会把类变成 Bean？
3. 构造器注入 vs @Autowired 字段注入，哪个推荐？为什么？
4. 对照 NestJS，@Service 对应什么？构造器注入对应什么？

## 本章小结

- IOC = 不用自己 new，容器帮你 new 并注入。
- Bean = 被容器管理的对象；@Service/@Component 注册 Bean。
- 推荐构造器注入，@Autowired 字段注入认识即可。

## 翻译练习（配合 labs）

labs/ch07-依赖注入IOC/ 给了 Service + Controller，看 Spring 怎么自动装配。

下一章 → [第 8 章：三层架构](/02-SpringBoot核心/03-三层架构)
