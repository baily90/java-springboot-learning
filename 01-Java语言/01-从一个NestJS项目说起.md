# 第1章：从一个 NestJS 项目说起

## 引言

你十年前端、还搭过 NestJS。现在为了承接业务系统，你打开了一个 Java 项目（Spring Boot 那种），第一眼大概是这个表情：

- `pom.xml` 是什么？我的 `package.json` 呢？
- `public static void main` 这一长串是什么鬼？
- `.class` 文件哪来的？为什么没有 dist？
- 为什么连 `System.out.println` 打印都要写这么长？

别慌。**Java 项目和你熟的 TS/NestJS 项目，本质是同一个东西换了套更「正式」的穿法。** 这一章把它逐块翻译过来，建立整张地图。

## 1.1 语言关系：Java 就是「强制版的 TypeScript」

你 TS 的静态类型思维，在 Java 里不是「可选」，而是「必须」。

| TypeScript | Java |
|---|---|
| 静态类型（可选 any） | 静态类型（强制，没有 any） |
| 编译成 JS | 编译成字节码 .class |
| Node.js / 浏览器跑 JS | JVM 跑字节码 |
| interface / type | interface / class |
| 面向对象（可选） | 面向对象（强制，一切皆 class） |

## 1.2 运行方式：编译 + JVM

TS 的流程是：写 .ts → tsc 编译成 .js → Node 跑。Java 几乎一样：

```
写 .java  →  javac 编译成 .class 字节码  →  JVM 运行
```

对照：

| 前端 | Java |
|---|---|
| .ts | .java |
| tsc / vite build | javac（Maven 帮你调） |
| .js 产物 | .class 字节码 |
| Node.js 运行时 | JVM |

所以「JVM」就是 Java 的「Node.js」——一个跨平台的运行时。这就是 Java 引以为傲的「一次编写，到处运行」。

## 1.3 包管理：npm → Maven/Gradle

| 前端 | Java |
|---|---|
| npm / pnpm | Maven / Gradle |
| package.json | pom.xml（Maven）/ build.gradle（Gradle） |
| node_modules | ~/.m2/repository（本地依赖仓库） |
| npm install | mvn install（自动下载依赖） |
| nest new | start.spring.io（Spring Initializr） |

**pom.xml 长这样**（对照 package.json）：

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
</dependencies>
```

本资料统一用 **Maven + JDK 21**（当前 LTS 主流）。

## 1.4 一切皆 class：main 入口

这是 Java 和 TS 最大的「文化冲击」：**Java 里没有顶层函数，一切都得在 class 里**。入口是固定的 `main` 方法：

```java
public class Main {
    public static void main(String[] args) {
        System.out.println("Hello Java");   // 对照 console.log
    }
}
```

对照 NestJS 的入口：

```ts
// NestJS main.ts
async function bootstrap() {
  await NestFactory.create(AppModule);
}
```

拆解 `public static void main`：

- `public`：公开，可被外部调用
- `static`：静态，不需要 new 就能调（对照 JS 的静态方法）
- `void`：无返回值
- `String[] args`：命令行参数（对照 process.argv）

## 1.5 项目结构对照

```
NestJS 项目                    Spring Boot 项目
├── package.json           →   pom.xml
├── node_modules/          →   无（依赖在 ~/.m2）
├── src/
│   ├── main.ts            →   src/main/java/.../Application.java
│   └── app.module.ts      →   ...（@SpringBootApplication）
└── tsconfig.json          →   （无，类型是语言的一部分）
```

## 灵魂拷问

1. Java 编译成什么？由谁运行？
2. JVM 对照前端的什么？
3. pom.xml 对照什么？依赖装到哪？
4. 为什么 Java 里连打印都要写在 class 里？
5. `public static void main` 的 static 是什么？

## 本章小结

- Java = 强制静态类型的 TS，编译成字节码由 JVM 运行。
- Maven/pom.xml ≈ npm/package.json，依赖装到 ~/.m2。
- 一切皆 class，入口是 `main` 方法。
- JDK 21 + Maven + Spring Boot 3.x 是本资料的基线。

## 翻译练习（配合 labs）

跑 labs/ch01-从一个NestJS项目说起/，用 `java Main.java` 执行你的第一个 Java 程序。

下一章 → [第 2 章：Java 语法速查（TS 对照）](/01-Java语言/02-Java语法速查)
