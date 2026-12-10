import java.util.*;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        // 集合
        List<String> list = new ArrayList<>();
        list.add("a"); list.add("b"); list.add("c");
        System.out.println("list: " + list + " 长度 " + list.size());

        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        System.out.println("map: " + map.getOrDefault("x", 0));

        // Stream = map/filter/reduce
        List<Integer> nums = List.of(1, 2, 3, 4, 5);
        List<Integer> r = nums.stream()
                .filter(x -> x > 2)
                .map(x -> x * 2)
                .collect(Collectors.toList());
        System.out.println("stream: " + r);
    }
}
