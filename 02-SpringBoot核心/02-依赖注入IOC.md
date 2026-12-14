# 第7章：依赖注入 IOC

> 这是 Spring 的**心脏**，也是新手最容易懵、但必须吃透的一块。主线项目里，我们的 UserController 要用到 UserService，靠的就是这一章的机制。

## 场景引入

上一节我们让 Controller 直接返回假数据。真实项目里，Controller 不该自己处理业务，应该交给 Service 层。那问题来了：**Controller 怎么拿到 UserService 的实例？**

新手第一反应是 new 一个：

```java
@RestController
public class UserController {
    private UserService userService = new UserService();  // 自己 new
}
```

这样能跑，但有个大问题：如果以后 UserService 依赖别的（比如 UserMapper），或者想换实现、想测试，你都得回来改代码。Spring 的解决方案就是 **IOC + 依赖注入**——对象不由你 new，由 Spring 容器统一创建和管理，你需要谁就「声明要谁」，容器帮你塞进来。

## 核心概念

### IOC：控制反转

**IOC（Inversion of Control，控制反转）= 对象创建的「控制权」从你手里，交到了 Spring 容器手里。**

| 方式 | 谁创建对象 | 代码 |
|---|---|---|
| 传统（自己 new） | 你自己 | UserService s = new UserService() |
| IOC（容器管） | Spring 容器 | 你只声明「我要 UserService」，容器帮你 new |

### DI：依赖注入

**DI（Dependency Injection，依赖注入）= IOC 的具体实现方式**——容器创建好对象后，把它的依赖「注入」进去。

两者关系：IOC 是「思想」（控制权反转），DI 是「手段」（怎么把依赖塞进去）。面试常问，记这个关系。

### 前端类比（你熟）

| NestJS | Spring |
|---|---|
| @Injectable() | @Service / @Component |
| providers | Bean |
| constructor(private svc: XService) | 构造器注入 |
| 模块容器 | IOC 容器 |
| useContext() 从 Provider 拿 | 从容器拿 Bean |

## 手把手实操：给用户系统加 Service 层

### 第 1 步：建 UserService

```java
package com.example.usermanage.service;

import org.springframework.stereotype.Service;
import java.util.List;

@Service                     // 标记这个类要被 Spring 管理（注册成 Bean）
public class UserService {

    public List<String> listUsers() {
        // 暂时返回假数据，第 3 章接数据库后再改
        return List.of("牛马", "旺财", "张三");
    }
}
```

### 第 2 步：改造 UserController，注入 UserService

```java
package com.example.usermanage.controller;

import com.example.usermanage.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
public class UserController {

    private final UserService userService;      // 声明依赖

    public UserController(UserService userService) {  // 构造器注入
        this.userService = userService;
    }

    @GetMapping("/users")
    public List<String> listUsers() {
        return userService.listUsers();         // 使用注入的 Service
    }
}
```

**这里发生了什么**：Spring 启动时扫描到 @Service 的 UserService，把它 new 好放进容器；扫描到 UserController 的构造器需要 UserService，就从容器里取出来、自动传给构造器。**整个过程你没写一个 new。**

### 第 3 步：运行验证

启动后访问：

```bash
curl http://localhost:8080/users
# 输出：["牛马","旺财","张三"]
```

能跑通，说明依赖注入生效了。

## 深入原理

### 哪些注解会把类变成 Bean

| 注解 | 作用 | 语义 |
|---|---|---|
| @Component | 通用组件 | 不知道归哪类就用它 |
| @Service | 业务逻辑层 | 语义上是 Service（和 @Component 本质一样） |
| @Repository | 数据访问层 | 同上，语义是 DAO/Mapper |
| @Controller / @RestController | 接口层 | 同上 |
| @Configuration + @Bean | 手动注册第三方类 | 当类不是你自己写的（如第三方库），用 @Bean 方法注册 |

@Service、@Repository、@Controller 本质都是 @Component 的「语义化别名」，功能一样，只是让代码可读性更好。

### 三种注入方式

```java
// 构造器注入（推荐）——依赖不可变（final），测试时好传 mock
@RestController
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) {
        this.userService = userService;
    }
}

// 字段注入（@Autowired）——老代码常见，但依赖可变、难测试
@RestController
public class UserController {
    @Autowired
    private UserService userService;
}

// Setter 注入——依赖可选时用
@RestController
public class UserController {
    private UserService userService;
    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }
}
```

**推荐构造器注入**，理由：依赖用 final 声明不可变、必须显式传入（缺了编译就报错）、单测好传 mock。这也是 Spring 官方和 NestJS 默认的做法。

> 小知识：Spring 4.3+ 后，**只有一个构造器时，@Autowired 可以省略**（上面构造器注入就没写 @Autowired）。

### @Autowired vs @Resource

| | @Autowired | @Resource |
|---|---|---|
| 来源 | Spring 提供 | Java 标准（jakarta.annotation） |
| 默认按什么找 | 按类型（byType） | 先按名称（byName），找不到再按类型 |
| 常用 | 更常用 | 老项目常见 |

日常用 @Autowired（或直接构造器注入）就够，认识 @Resource 即可。

### Bean 的生命周期

面试高频。一个 Bean 从创建到销毁：

```
实例化（new）→ 属性注入（注入依赖）→ 初始化（@PostConstruct）
→ 使用 → 销毁（@PreDestroy）
```

```java
@Service
public class UserService {
    @PostConstruct
    public void init() {
        System.out.println("UserService 初始化完成");  // 实例化+注入后调用
    }

    @PreDestroy
    public void destroy() {
        System.out.println("UserService 销毁");        // 容器关闭时调用
    }
}
```

### 循环依赖

```java
@Service
public class AService {
    private final BService b;   // A 依赖 B
    public AService(BService b) { this.b = b; }
}

@Service
public class BService {
    private final AService a;   // B 依赖 A → 循环了！
    public BService(AService a) { this.a = a; }
}
```

构造器注入会**直接启动报错**（The dependencies of some of the beans ... form a cycle），这其实是好事——逼你发现设计问题。解决：重新设计（拆出第三个类），或临时用 @Lazy 延迟注入（治标不治本）。

### 多个同类型 Bean 怎么办

如果接口有多个实现类，注入时 Spring 不知道选哪个：

```java
// 方案一：@Primary 标记默认用哪个
@Service
@Primary
public class UserServiceImplA implements UserService { ... }

// 方案二：@Qualifier 指定注入哪个
public UserController(@Qualifier("userServiceImplB") UserService userService) { ... }
```

## 常见坑与报错

### 坑 1：Field userService required a bean of type ... that could not be found

原因：UserService 类忘了加 @Service，或不在 @SpringBootApplication 的扫描范围内（比如包名写错、放到了外层包）。

排查：确认类上有 @Service，且和入口类在**同一个根包下**（com.example.usermanage）。

### 坑 2：循环依赖报错

上面讲了，构造器注入会直接报错。别急着 @Lazy，先想想是不是设计问题。

### 坑 3：null 空指针，注入的 Bean 是 null

原因：用了字段注入但没加 @Autowired，或自己 new 了一个 Controller 导致注入失效。

## 灵魂拷问

1. IOC 的「反转」指的是什么反转了？IOC 和 DI 什么关系？
2. Bean 是什么？@Service 和 @Component 有区别吗？
3. 三种注入方式分别是什么？为什么推荐构造器注入？
4. @Autowired 和 @Resource 的默认查找方式有什么不同？
5. Bean 的生命周期分哪几步？@PostConstruct 什么时候执行？
6. 循环依赖为什么会报错？怎么解决？

## 本章小结

- IOC = 对象创建的「控制权」交给容器，DI = 容器把依赖「注入」给你的具体方式。
- Bean = 被容器管理的对象；@Service/@Component 等注解把类注册成 Bean。
- 推荐构造器注入（依赖 final、易测试），字段注入 @Autowired 认识即可。
- Bean 生命周期：实例化 → 注入 → 初始化(@PostConstruct) → 使用 → 销毁(@PreDestroy)。
- 循环依赖要重新设计，别滥用 @Lazy。

## 练习（配合 labs）

跑 labs/ch07-依赖注入IOC/，看 Service + Controller 怎么自动装配。

练习：给用户系统再加一个 OrderService，让 UserService 依赖 OrderService（构造器注入），体会「依赖的依赖」容器怎么层层解决。

下一章 → [第 8 章：三层架构](/02-SpringBoot核心/03-三层架构)
