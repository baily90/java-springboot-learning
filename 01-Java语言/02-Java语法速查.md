# 第2章：Java 语法速查（TS 对照）

> 你会 TS，所以这章是「翻译表」，不是「教程」。Java 语法和 TS 高度相似，读到哪儿不会就回来查。

## 场景引入

从这一章开始动手写 Java。目标是：能用 Java 写出变量、控制流、方法、字符串、数组，并且跑起来。全程用 TS 对照。

## 前置准备

JDK 21（已装）。本章代码都是单文件，`java 文件名.java` 直接跑。

## 核心概念 + 手把手实操

### 变量与类型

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

### 控制流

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

switch (status) { case 1: ...; break; default: ...; }
```

### 方法（函数）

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

### 字符串

Java 没有 f-string，用 `+` 拼接或 `String.format`：

```java
String s = "hi " + name;
String s2 = String.format("hi %s", name);   // 对照 f'hi {name}'

"hello".length()          // 对照 'hello'.length
"hello".substring(1, 3)   // 对照 slice(1, 3)
"hello".equals(other)     // 字符串比较用 equals，别用 ==！
```

### 数组

```java
int[] nums = {1, 2, 3};          // 定长数组
String[] names = new String[3];  // 声明定长数组
nums.length;                     // 对照 arr.length（属性不是方法）
```

## 运行验证

写一个 `Main.java` 跑起来：

```java
public class Main {
    public static void main(String[] args) {
        int age = 30;
        String name = "牛马";
        if (name.equals("牛马")) {
            System.out.println(String.format("hi %s，年龄 %d", name, age));
        }
        int[] nums = {1, 2, 3};
        for (int n : nums) {
            System.out.println(n * 2);
        }
    }
}
```

```bash
java Main.java
# hi 牛马，年龄 30
# 2
# 4
# 6
```

## 深入原理：基本类型 vs 引用类型

这是 Java 和 TS 最大的区别之一：

| | 基本类型 | 引用类型 |
|---|---|---|
| 是什么 | 存值本身 | 存对象引用（地址） |
| 例子 | int、double、boolean | String、数组、对象 |
| 比较 | `==` 比值 | `==` 比地址，`.equals()` 比值 |
| 默认值 | 0 / false | null |

**所以字符串比较必须用 `.equals()`**——`==` 比较的是引用地址，不是内容：

```java
String a = "牛马";
String b = new String("牛马");
a == b;          // false（地址不同）
a.equals(b);     // true（内容相同）
```

## 常见坑与报错

### 坑 1：字符串用 == 比较

```java
if (name == "牛马") { ... }   // 错！可能 false
if (name.equals("牛马")) { ... }   // 对
```

### 坑 2：String 小写写成 string

Java 的字符串类型是 `String`（大写），`string` 会编译报错。

### 坑 3：类型不匹配

```java
int age = 30;
String s = age;   // 错！int 不能直接赋给 String
String s = String.valueOf(age);   // 对，显式转换
```

### 坑 4：数组越界

```java
int[] nums = {1, 2, 3};
nums[3];   // 错！ArrayIndexOutOfBoundsException，索引从 0 到 2
```

## 灵魂拷问

1. Java 的 String 为什么大写？number 对应哪些类型？
2. Java 有 const/let 吗？常量用什么？
3. 字符串比较为什么用 equals 不用 ==？
4. 基本类型和引用类型有什么区别？
5. 数组和 TS 数组最大的区别？

## 本章小结

- 类型声明写前面（int/String/boolean/double），var 可推断。
- 方法必须在 class 里，带返回类型。
- 字符串用 equals 比较，用 + / format 拼接。
- 数组定长，动态列表用 List（下章）。
- 基本类型 == 比值，引用类型 == 比地址。

## 练习（配合 labs）

跑 labs/ch02-Java语法速查/Main.java。

练习：写一个程序，声明几种类型的变量，用 if/for 处理，最后用 String.format 打印结果。

下一章 → [第 3 章：面向对象](/01-Java语言/03-面向对象)
