# 第2章：Java 语法速查

## 场景引入

你写过 TypeScript，Java 的语法大部分一眼能看懂，但有些"长得像、其实不一样"的地方会坑你——比如字符串比较不能用 `==`、基本类型和包装类型是两回事、`equals` 和 `hashCode` 的约定。

这一章是**速查 + 重点坑**：不讲每个语法，只讲"TS 开发者写 Java 最容易踩的差异点"。

## 核心概念

### 一句话说清它解决什么问题

**这一章解决"快速上手 Java 语法 + 避开 TS 习惯带来的坑"的问题。**

### 深入原理（机制级）

#### 1. 基本类型 vs 包装类型（最大的坑）

Java 有 8 种**基本类型**（`int`、`long`、`double`、`boolean` 等），和对应的**包装类型**（`Integer`、`Long`、`Double`、`Boolean`）：

| 基本类型 | 包装类型 |
|---------|---------|
| int | Integer |
| long | Long |
| double | Double |
| boolean | Boolean |

关键机制：

- **基本类型是值，包装类型是对象**。
- 包装类型可以是 `null`，基本类型不能。
- 数据库字段、集合（List/Map）里必须用包装类型（集合不能装基本类型）。

```java
int age = 18;              // 基本类型，不能为 null
Integer score = null;      // 包装类型，可以为 null

List<Integer> ids = new ArrayList<>();   // 集合里用包装类型，不能是 List<int>
```

**最常见的坑**：数据库查出来的字段（MyBatis 映射）用包装类型，因为数据库字段可能为 NULL，基本类型接不住 NULL 会报错。

#### 2. 字符串比较不能用 ==（第二个大坑）

```java
String a = new String("hello");
String b = new String("hello");

a == b            // false！比较的是引用（是不是同一个对象）
a.equals(b)       // true！比较的是内容
```

关键机制：**`==` 比较的是"引用"（是不是同一个对象），`equals` 比较的是"内容"**。字符串内容比较必须用 `equals`。这是 TS 开发者最容易踩的坑。

#### 3. equals 和 hashCode 的约定

Java 有个铁律：**两个对象 `equals` 相等，`hashCode` 必须相等**（反之不一定）。

为什么重要？因为 `HashMap`/`HashSet` 先用 `hashCode` 定位桶，再用 `equals` 比较。如果你重写了 `equals` 却没重写 `hashCode`，对象放进 HashMap 后会"找不到"（hashCode 不一致，定位到错误的桶）。

```java
// 用 Lombok 的 @Data 自动生成 equals/hashCode，别手写
@Data
public class User {
    private Long id;
    private String name;
}
```

#### 4. 常见语法对照（TS → Java）

| TypeScript | Java |
|-----------|------|
| `const` / `let` | `final`（常量） / 无（变量） |
| `interface` | `interface`（或 `abstract class`） |
| `number` | `int`/`long`/`double` 等 |
| `null` / `undefined` | 只有 `null`（没有 undefined） |
| `===` | `equals()`（对象）/ `==`（基本类型） |

### 行业最佳实践怎么用

- **数据库字段、集合元素用包装类型**（能表示 NULL）。
- **字符串比较用 `equals`，永远别用 `==`**。
- **用 Lombok**（`@Data`、`@Getter`、`@Setter`）自动生成 getter/setter/equals/hashCode，别手写样板代码。

## 概念辨析

| 易混点 | 区别 |
|--------|------|
| **基本类型 vs 包装类型** | 基本类型是值（不能 null）；包装类型是对象（能 null）。 |
| **`==` vs `equals`** | `==` 比引用；`equals` 比内容。 |
| **`final` vs `const`** | `final` 变量引用不可变；`const` 类似但语义略有差异。 |

## 灵魂拷问

**Q1：为什么数据库字段要用包装类型？**

因为数据库字段可能为 NULL，而基本类型（如 `int`）接不住 NULL，MyBatis 映射时会报错。**包装类型（`Integer`）能为 null，才能正确表示"数据库里的空值"。**

**Q2：为什么字符串比较不能用 ==？**

因为 `==` 比较的是"引用"（内存地址），不是内容。两个内容相同的字符串，如果是不同对象，`==` 返回 false。**比较内容用 `equals`。**

**Q3：为什么重写 equals 必须重写 hashCode？**

因为 HashMap/HashSet 靠 hashCode 定位。如果 equals 相等但 hashCode 不同，两个"相等"的对象会被放到不同的桶，HashMap 就"找不到"了。**这是 Java 集合正确性的铁律。**

## 最佳实践

**DO ✅**

- 数据库字段、集合用包装类型。
- 字符串比较用 equals。
- 用 Lombok 生成样板代码。

**DON'T ❌**

- 不要用 == 比较字符串内容。
- 不要数据库字段用基本类型（NULL 会炸）。
- 不要手写 getter/setter/equals/hashCode（用 Lombok）。

## 代码实战

```java
// 字符串比较
String name = "张三";
if ("张三".equals(name)) {   // 常量放前面，防 NPE
    System.out.println("匹配");
}

// Lombok 自动生成样板代码
@Data
public class Product {
    private Long id;          // 包装类型（能表示 NULL）
    private String name;
    private BigDecimal price; // 金额用 BigDecimal
}
```

## 实操练习

1. 写一个类，分别用 == 和 equals 比较字符串，观察结果。
2. 用 Lombok @Data 生成一个实体类。

**验收标准：**

- [ ] 能说清 == 和 equals 的区别，字符串用 equals
- [ ] 数据库实体字段用包装类型
- [ ] 会用 Lombok @Data

## 踩坑与排障

**坑：字符串用 == 比较，偶发"不相等"**

- **症状**：两个内容相同的字符串，== 比较结果不稳定（有时 true 有时 false）。
- **根因**：== 比引用，字符串常量池导致"有时是同一个对象有时不是"。
- **修复**：内容比较一律用 equals。

## 本章小结

- 基本类型 vs 包装类型：数据库/集合用包装类型。
- 字符串比较用 equals，别用 ==。
- equals/hashCode 约定是集合正确性的铁律，用 Lombok 自动生成。

**它在学习链上的位置**：这一章是"语法地基"——避开这些坑，后面写 Spring 代码才不会莫名踩雷。
