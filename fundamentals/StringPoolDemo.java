package fundamentals;

//Author @dsa.java.hub

/**
 * == vs equals() and the String pool.
 * String literals with the same text share ONE object in the pool, so == is true for them.
 * new String(...) always creates a separate object, so == is false even though the text is equal.
 * Use equals() to compare text. The identity hash codes below are different on every run.
 */
public class StringPoolDemo {

    public static void main(String[] args) {
        String a = "java";
        String b = "java";                  // same literal -> same pooled object as a
        String c = new String("java");      // a brand-new object on the heap

        System.out.println("a == b      : " + (a == b));
        System.out.println("a == c      : " + (a == c));
        System.out.println("a.equals(c) : " + a.equals(c));
        System.out.println("c.intern() == a : " + (c.intern() == a));     // intern() returns the pooled object
        System.out.println("hash a/b/c id: " + System.identityHashCode(a) + " " + System.identityHashCode(b)
                + " " + System.identityHashCode(c));
    }
}
