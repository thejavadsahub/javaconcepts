package fundamentals;

//Author @dsa.java.hub

/**
 * Why String is immutable.
 * Three variables can safely share one String because nobody can change it. With a mutable
 * StringBuilder, changing it through one variable silently changes it for all of them.
 */
public class StringImmutabilityDemo {

    public static void main(String[] args) {
        // Mutable: three references to ONE StringBuilder
        StringBuilder role = new StringBuilder("admin");
        StringBuilder cacheKey = role;
        StringBuilder logged = role;
        role.replace(0, 5, "guest");
        System.out.println("StringBuilder -> role=" + role + " cacheKey=" + cacheKey + " logged=" + logged);

        // Immutable: three references to ONE pooled String
        String r = "admin";
        String c = "admin";
        String l = "admin";
        System.out.println("pool shared: r==c " + (r == c) + ", c==l " + (c == l));

        String before = r;
        r = r.replace("admin", "guest");            // creates a NEW String; the others are untouched
        System.out.println("String -> r=" + r + " c=" + c + " l=" + l + " | new object? " + (r != before));
        System.out.println("hash cached: \"admin\".hashCode()=" + c.hashCode());   // safe to cache because it never changes
    }
}
