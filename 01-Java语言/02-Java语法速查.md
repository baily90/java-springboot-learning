# 第2章：Java 语法速查（TS 对照）

## 引言

你会 TS，所以这章是「翻译表」，不是「教程」。Java 语法和 TS 高度相似，读到哪儿不会就回来查。

## 2.1 变量与类型

```ts
// TS
let age: number = 30;
const name: string = '牛马';
```

```java
// Java
int age = 30;
String name = "牛马";      // 注意 String 大写
boolean ok = true;
double price = 9.9;
var x = 10;              // Java 10+ 类型推断，对照 const/let
```

| TS | Java |
|---|---|
| number | int / long / double / float |
| string | String（大写） |
| boolean | boolean |
| null / undefined | null（没有 undefined） |
| any | 无（泛型 Object 近似） |

**没有 const/let**：Java 里 `final` 表常量，普通变量直接声明类型。

## 2.2 控制流

```java
if (age > 18) {
    System.out.println("成年");
} else if (age == 18) {
    System.out.println("刚好");
} else {
    System.out.println("未成年");
}

for (int i = 0; i < 10; i++) { ... }        // 经典 for
for (String s : list) { ... }               // 增强 for，对照 for...of
while (x > 0) { ... }

switch (status) { case 1: ...; break; default: ...; }   // 对照 switch
```

## 2.3 方法（函数）

```ts
// TS
function greet(name: string): string { return 'hi ' + name; }
```

```java
// Java：方法必须在 class 里，带返回类型
public String greet(String name) {
    return "hi " + name;
}
```

## 2.4 字符串

Java 没有 f-string，用 `+` 拼接或 `String.format`：

```java
String s = "hi " + name;
String s2 = String.format("hi %s", name);   // 对照 f'hi {name}'

"hello".length()          // 对照 'hello'.length
"hello".substring(1, 3)   // 对照 slice(1, 3)
"hello".equals(other)     // 字符串比较用 equals，别用 ==！
```

**坑**：字符串比较必须用 `.equals()`，`==` 比较的是引用地址（对照 JS 的 === 比较对象）。

## 2.5 数组

```java
int[] nums = {1, 2, 3};          // 定长数组，对照普通数组
String[] names = new String[3];  // 声明定长数组
nums.length;                     // 对照 arr.length（注意是属性不是方法）
```

> 数组是定长的、原始的类型。真正常用的动态列表是 `List`（第 4 章）。

## 灵魂拷问

1. Java 的 String 为什么大写？number 对应哪些类型？
2. Java 有 const/let 吗？常量用什么？
3. 字符串比较为什么用 equals 不用 ==？
4. 数组和 TS 数组最大的区别是什么？

## 本章小结

- 类型声明写前面（int/String/boolean/double），var 可推断。
- 方法必须在 class 里，带返回类型。
- 字符串用 equals 比较，用 + / format 拼接。
- 数组定长，动态列表用 List（下章）。

## 翻译练习（配合 labs）

跑 labs/ch02-Java语法速查/，把里面每段 Java 注释成对应的 TS。

下一章 → [第 3 章：面向对象](/01-Java语言/03-面向对象)
