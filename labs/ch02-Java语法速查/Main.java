import java.util.List;

public class Main {
    public static void main(String[] args) {
        // 变量与类型
        int age = 30;
        String name = "牛马";
        boolean ok = true;
        var price = 9.9;   // 类型推断

        // 字符串：equals 比较，format 拼接
        if (name.equals("牛马")) {
            System.out.println(String.format("hi %s，年龄 %d", name, age));
        }

        // for 循环 + 数组
        int[] nums = {1, 2, 3};
        for (int n : nums) {            // 增强 for = for...of
            System.out.println(n * 2);
        }
    }
}
