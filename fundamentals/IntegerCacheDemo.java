package fundamentals;

//Author @dsa.java.hub
import java.util.List;

/**
 * The Integer cache: why 127 == 127 is true but 128 == 128 is false.
 *
 * "Integer a = 127;" is compiled to Integer.valueOf(127). valueOf() keeps ready-made Integer objects
 * for -128 to 127 and hands out the SAME object every time. Outside that range it creates a NEW
 * object on every call, and == compares object references, not values. equals() compares values.
 * Rule: compare Integer objects with equals() (or unbox them first), never with ==.
 * (The upper limit can be raised with -XX:AutoBoxCacheMax=1000, which is one more reason not to rely on ==.)
 */
public class IntegerCacheDemo {

    public static void main(String[] args) {
        Integer a = 127;
        Integer b = 127;
        System.out.println("127 == 127            : " + (a == b));

        Integer c = 128;
        Integer d = 128;
        System.out.println("128 == 128            : " + (c == d));
        System.out.println("128 equals 128        : " + c.equals(d));
        System.out.println("128 after unboxing    : " + (c.intValue() == d.intValue()));

        // Find the edges of the cache by asking valueOf() twice and comparing the two objects.
        int high = 0;
        while (Integer.valueOf(high + 1) == Integer.valueOf(high + 1)) high++;
        int low = 0;
        while (Integer.valueOf(low - 1) == Integer.valueOf(low - 1)) low--;
        System.out.println("cached range (found by probing): " + low + " to " + high);

        // The trap in real code: ids from a list. Small ids "work", big ids silently fail.
        List<Integer> ids = List.of(100, 100, 5000, 5000);
        System.out.println("ids 100 vs 100        : == " + (ids.get(0) == ids.get(1)) + ", equals " + ids.get(0).equals(ids.get(1)));
        System.out.println("ids 5000 vs 5000      : == " + (ids.get(2) == ids.get(3)) + ", equals " + ids.get(2).equals(ids.get(3)));
    }
}
