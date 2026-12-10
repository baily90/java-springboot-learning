# 第4章：集合与 Stream

## 引言

Java 的数组是定长的、原始的类型。真正常用的是**集合框架**（List/Map/Set）+ **Stream**——后者就是你的 `map/filter/reduce` 链。

## 4.1 集合：对照 Array / Object / Set

| TS | Java | 说明 |
|---|---|---|
| Array | `List`（ArrayList） | 动态数组 |
| Object / Map | `Map`（HashMap） | 键值对 |
| Set | `Set`（HashSet） | 去重 |

```java
import java.util.*;

List<String> list = new ArrayList<>();   // 对照 []
list.add("a");
list.add("b");
list.get(0);            // 对照 arr[0]
list.size();            // 对照 arr.length

Map<String, Integer> map = new HashMap<>();  // 对照 {}
map.put("a", 1);
map.get("a");          // 对照 obj['a']
map.getOrDefault("x", 0);  // 对照 obj.x ?? 0

Set<String> set = new HashSet<>();   // 去重
```

## 4.2 Stream：就是 map/filter/reduce

```ts
// TS
const r = nums.filter(x => x > 2).map(x => x * 2);
```

```java
// Java Stream
import java.util.stream.Collectors;

List<Integer> r = nums.stream()
    .filter(x -> x > 2)
    .map(x -> x * 2)
    .collect(Collectors.toList());   // 最后 collect 收回来
```

对照：

| TS 数组方法 | Java Stream |
|---|---|
| .filter(p) | .filter(x -> p) |
| .map(f) | .map(x -> f) |
| .reduce(acc, f) | .reduce(acc, (a, b) -> f) |
| .forEach(f) | .forEach(x -> f) |
| .some(p) | .anyMatch(x -> p) |
| 链式直接得结果 | 链式后要 .collect() 收回 |

**关键差异**：Stream 是「惰性」的，最后必须 `collect()` 或 `toList()` 才能得到结果（对照你链式完直接拿结果）。

## 4.3 Lambda：就是箭头函数

```ts
const double = (x) => x * 2;
```

```java
// Java Lambda
Function<Integer, Integer> double_ = x -> x * 2;
// 或直接内联：list.stream().map(x -> x * 2)
```

语法几乎一样，只是 Java 的 Lambda 要写在「函数式接口」的位置上（一个只有一个抽象方法的接口）。

## 灵魂拷问

1. 动态数组用 List 还是数组？
2. Stream 链最后为什么要 collect？
3. Lambda 对照 TS 的什么？
4. map.getOrDefault 对照 JS 的什么？

## 本章小结

- List/Map/Set 对照 Array/Object/Set，用 ArrayList/HashMap/HashSet。
- Stream 就是 map/filter/reduce 链，最后 collect 收回。
- Lambda 就是箭头函数，写在函数式接口的位置。

## 翻译练习（配合 labs）

跑 labs/ch04-集合与Stream/，把集合和 Stream 各跑一遍。

下一章 → [第 5 章：注解 @](/01-Java语言/05-注解)
