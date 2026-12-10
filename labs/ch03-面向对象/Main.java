public class Main {
    public static void main(String[] args) {
        Dog dog = new Dog("旺财");
        dog.speak();                    // 汪汪

        User u = new User("牛马", 30);   // record
        System.out.println(u.name() + " " + u.age());
    }
}

interface Animal { void speak(); }

class Dog implements Animal {
    private String name;
    public Dog(String name) { this.name = name; }
    @Override
    public void speak() { System.out.println(name + " 汪汪"); }
}

record User(String name, int age) {}
