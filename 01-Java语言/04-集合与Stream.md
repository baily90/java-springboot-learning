# 第4章：集合与 Stream

> Java 的数组是定长的、原始的类型。真正常用的是集合框架（List/Map/Set）+ Stream——后者就是你的 map/filter/reduce 链。

## 场景引入

前面用数组存数据，但数组定长、不能动态增删。真实项目里用 List、Map、Set，配合 Stream 做数据变换。这一章把这套用 TS 对照讲透。

## 核心概念 + 手把手实操

### 集合：对照 Array / Object / Set

| TS | Java | 说明 |
|---|---|---|
| Array | List（ArrayList） | 动态数组 |
| Object / Map | Map（HashMap） | 键值对 |
| Set | Set（HashSet） | 去重 |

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

### Stream：就是 map/filter/reduce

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

| TS 数组方法 | Java Stream |
|---|---|
| .filter(p) | .filter(x -> p) |
| .map(f) | .map(x -> f) |
| .reduce(acc, f) | .reduce(acc, (a, b) -> f) |
| .forEach(f) | .forEach(x -> f) |
| .some(p) | .anyMatch(x -> p) |
| 链式直接得结果 | 链式后要 .collect() 收回 |

### Lambda：就是箭头函数

```ts
const double = (x) => x * 2;
```

```java
// Java Lambda
Function<Integer, Integer> double_ = x -> x * 2;
// 或直接内联：list.stream().map(x -> x * 2)
```

## 运行验证

```java
import java.util.*;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        List<String> list = new ArrayList<>();
        list.add("a"); list.add("b"); list.add("c");
        System.out.println("list: " + list + " 长度 " + list.size());

        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        System.out.println("map: " + map.getOrDefault("x", 0));

        List<Integer> nums = List.of(1, 2, 3, 4, 5);
        List<Integer> r = nums.stream()
                .filter(x -> x > 2)
                .map(x -> x * 2)
                .collect(Collectors.toList());
        System.out.println("stream: " + r);
    }
}
```

```bash
java Main.java
# list: [a, b, c] 长度 3
# map: 0
# stream: [6, 8, 10]
```

## 深入原理

### 为什么 Stream 最后要 collect

Stream 是「惰性」的——filter/map 这些操作不会立即执行，只是「声明了要做什么」。直到调用 collect（终止操作），才真正执行整条链。这跟 TS 链式「立即执行」不一样。

### 集合实现类怎么选

| 接口 | 常用实现 | 场景 |
|---|---|---|
| List | ArrayList | 默认，随机访问快 |
| List | LinkedList | 频繁头尾增删 |
| Map | HashMap | 默认 |
| Set | HashSet | 去重 |

### List.of 的坑

`List.of(1, 2, 3)` 返回的是**不可变**列表，不能 add/remove。要可变列表用 `new ArrayList<>()`。

## 常见坑与报错

### 坑 1：Stream 链式完忘了 collect

```java
List<Integer> r = nums.stream().filter(x -> x > 2);  // 错！返回 Stream 不是 List
```

filter/map 返回的是 Stream，要 collect 才得到 List。

### 坑 2：List.of 后 add 报错

```java
List.of(1, 2).add(3);  // 错！UnsupportedOperationException，不可变
```

### 坑 3：遍历时删除元素

```java
for (String s : list) {
    if (s.equals("a")) list.remove(s);  // 错！ConcurrentModificationException
}
```

遍历时删元素要用迭代器或 removeIf：`list.removeIf(s -> s.equals("a"))`。

### 坑 4：HashMap 取不存在的 key 返回 null

`map.get("x")` 不存在返回 null，后续操作可能空指针。用 `getOrDefault` 或先 `containsKey` 判断。

## 灵魂拷问

1. 动态数组用 List 还是数组？
2. Stream 链最后为什么要 collect？
3. Lambda 对照 TS 的什么？
4. map.getOrDefault 对照 JS 的什么？
5. List.of 和 new ArrayList 的区别？

## 本章小结

- List/Map/Set 对照 Array/Object/Set，用 ArrayList/HashMap/HashSet。
- Stream 就是 map/filter/reduce 链，最后 collect 收回。
- Lambda 就是箭头函数，写在函数式接口的位置。
- Stream 是惰性的，终止操作才执行。

## 练习（配合 labs）

跑 labs/ch04-集合与Stream/Main.java。

练习：给一个 List，用 Stream 完成「过滤偶数 → 平方 → 求和」。

下一章 → [第 5 章：注解 @](/01-Java语言/05-注解)
