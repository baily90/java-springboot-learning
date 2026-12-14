# 第1章：从一个 NestJS 项目说起

> 这是全书的「开篇概念篇」。用你熟得不能再熟的 NestJS/TS 项目，一次看懂 Java 项目的完整骨架。

## 场景引入

你十年 TS、还搭过 NestJS。现在打开一个 Java 的 Spring Boot 项目，第一眼大概是：

- `pom.xml` 是什么？我的 `package.json` 呢？
- `public static void main` 这一长串是什么？
- 为什么没有 `dist/`、没有 build 目录？
- 满地的 `.java` 文件怎么组织？

这一章把这些「陌生」逐一翻译成你熟悉的 TS/NestJS，建立整张地图。

## 前置准备

只需要装好 JDK 21（环境篇已装）。本章的代码是单文件，直接 `java` 命令就能跑，不用建项目。

## 核心概念：把 Java 项目翻译成 NestJS 项目

### 语言关系：Java ≈ 强制版的 TypeScript

| TypeScript | Java |
|---|---|
| 静态类型（可选 any） | 静态类型（强制，没有 any） |
| 编译成 JS | 编译成字节码 .class |
| Node.js 跑 JS | JVM 跑字节码 |
| interface / type | interface / class |
| 面向对象（可选） | 面向对象（强制，一切皆 class） |

### 运行方式：编译 + JVM

TS 的流程是「写 .ts → 编译成 .js → Node 跑」，Java 几乎一样：

```
写 .java  →  javac 编译成 .class 字节码  →  JVM 运行
```

| 前端 | Java |
|---|---|
| .ts | .java |
| tsc / vite build | javac（Maven 帮你调） |
| .js 产物 | .class 字节码 |
| Node.js 运行时 | JVM |

所以「JVM」就是 Java 的「Node.js」——一个跨平台的运行时。这就是 Java 引以为傲的「一次编写，到处运行」。

### 包管理：npm → Maven

| 前端 | Java |
|---|---|
| npm / pnpm | Maven / Gradle |
| package.json | pom.xml |
| node_modules | ~/.m2/repository（本地依赖仓库） |
| npm install | mvn install（自动下载依赖） |
| nest new | start.spring.io（Spring Initializr） |

### 项目结构对照

```
NestJS 项目                      Spring Boot 项目
├── package.json             →   pom.xml
├── node_modules/            →   无（依赖在 ~/.m2）
├── src/
│   ├── main.ts              →   src/main/java/.../Application.java
│   └── app.module.ts        →   （@SpringBootApplication）
└── tsconfig.json            →   （无，类型是语言的一部分）
```

## 手把手实操：第一个 Java 程序

### 第 1 步：写 Hello.java

```java
public class Hello {
    public static void main(String[] args) {
        System.out.println("Hello Java");
    }
}
```

逐行解释：

- `public class Hello`：定义一个类，类名必须和文件名一致（Hello.java → class Hello）
- `public static void main`：程序入口，固定的四件套
- `String[] args`：命令行参数（对照 process.argv）
- `System.out.println(...)`：打印，对照 console.log

### 第 2 步：运行

```bash
java Hello.java    # Java 11+ 支持单文件直接运行，不用先编译
# 输出：Hello Java
```

## 深入原理：public static void main 拆解

| 关键字 | 含义 | 对照 |
|---|---|---|
| public | 公开，可被外部调用 | export |
| static | 静态，不用 new 就能调 | 静态方法 |
| void | 无返回值 | 无 |
| main | 入口方法名（固定） | main.ts 的 bootstrap |

**为什么 main 是 static？** 因为 JVM 启动时还没创建任何对象，需要不依赖实例就能调用的入口，所以 main 必须是 static。

## 常见坑与报错

### 坑 1：类名和文件名不一致

```
错误：类 Hello 是公共的，应在 Hello.java 中声明
```

public class 名必须和文件名一致。Hello.java 里只能有 public class Hello。

### 坑 2：忘写 main 方法

```
错误：找不到 main 方法
```

运行一个类，它必须有 `public static void main(String[] args)` 入口。

### 坑 3：main 签名写错

main 方法的签名是固定的：`public static void main(String[] args)`。写成 `Main`、`main()`、少个参数都会报错。

### 坑 4：中文乱码

如果输出中文乱码，是文件编码不是 UTF-8。IDEA 里确认文件是 UTF-8 编码。

## 灵魂拷问

1. Java 编译成什么？由谁运行？
2. JVM 对照前端的什么？「一次编写到处运行」怎么理解？
3. pom.xml 对照什么？依赖装到哪？
4. 为什么 Java 里连打印都要写在 class 里？
5. main 为什么必须是 static？

## 本章小结

- Java = 强制静态类型的 TS，编译成字节码由 JVM 运行。
- Maven/pom.xml ≈ npm/package.json，依赖装到 ~/.m2。
- 一切皆 class，入口是 public static void main。
- JDK 21 + Maven + Spring Boot 3.x 是本资料的基线。

## 练习（配合 labs）

跑 labs/ch01-从一个NestJS项目说起/Main.java。

练习：把 Hello 类改成一个「打印自己名字」的程序，用 `java Hello.java` 跑起来。

下一章 → [第 2 章：Java 语法速查（TS 对照）](/01-Java语言/02-Java语法速查)
