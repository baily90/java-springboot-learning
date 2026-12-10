import java.lang.annotation.*;

public class Main {
    public static void main(String[] args) {
        // @Override 演示：Dog 覆盖了 Animal 的 speak
        new Dog().speak();
    }
}

// 自定义注解：只是个「标签」
@Retention(RetentionPolicy.RUNTIME)
@interface MyTag {
    String value();
}

@MyTag("这是一只狗")
class Dog {
    void speak() { System.out.println("汪汪"); }
}
