package fundamentals;

//Author @dsa.java.hub
public class WrapperAutoboxingDemo {

    public static void main(String[] args) {
        int primitive = 42;
        Integer boxed = primitive;  // autoboxing: int -> Integer, done implicitly
        int unboxed = boxed;        // unboxing: Integer -> int, done implicitly
        System.out.println("Autoboxed: " + boxed + " | Unboxed: " + unboxed);

        // Integer.valueOf() caches objects for -128 to 127, so autoboxing reuses the same object there
        Integer a = 127, b = 127;
        System.out.println("127: a == b      -> " + (a == b));
        System.out.println("127: a.equals(b) -> " + a.equals(b));

        // outside the cache range every autoboxing creates a new object
        Integer c = 200, d = 200;
        System.out.println("200: c == d      -> " + (c == d));
        System.out.println("200: c.equals(d) -> " + c.equals(d));
    }
}
