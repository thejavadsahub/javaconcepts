package functional;

//Author @dsa.java.hub
public class FunctionalInterfaceDemo {

    // exactly one abstract method: the compiler enforces this because of the annotation
    @FunctionalInterface
    interface Greeter {
        String greet(String name);
    }

    public static void main(String[] args) {
        Greeter greeter = name -> "Hello, " + name + "!";
        System.out.println("Custom Greeter:      " + greeter.greet("Asha"));

        java.util.function.Predicate<Integer> isEven = n -> n % 2 == 0;
        System.out.println("Predicate isEven(4): " + isEven.test(4));
        System.out.println("Predicate isEven(7): " + isEven.test(7));

        java.util.function.Function<String, Integer> length = s -> s.length();
        System.out.println("Function length(\"lambda\"): " + length.apply("lambda"));
    }
}
