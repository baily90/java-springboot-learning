# labs —— 每章可运行示例

文档正文之外的独立代码目录。每个有代码的章节一个子目录。

## 运行方式

**Java 语言部分（第 1-5 章）**：单文件，需 JDK 21（`java -version` 确认）：

```bash
cd labs/ch02-Java语法速查
java Main.java        # Java 11+ 支持单文件直接运行
```

**Spring Boot 及之后**：Maven 项目，用 Spring Initializr 生成骨架后粘贴代码，或直接看章节里的完整代码。

## 目录规划

| 目录 | 对应章节 |
|---|---|
| ch01-从一个NestJS项目说起/ | 第 1 章 |
| ch02-Java语法速查/ | 第 2 章 |
| ch03-面向对象/ | 第 3 章 |
| ch04-集合与Stream/ | 第 4 章 |
| ch05-注解/ | 第 5 章 |
| ch06-SpringBoot起手/ | 第 6 章（Spring Boot 起手） |
| ch07+ | 后续 Spring Boot / 微服务章节 |

> 正文写一章，labs 补一章。Java 语言部分已就绪，可直接跑。
