package functional;

//Author @dsa.java.hub
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Optional: 3 right ways to use it and 3 wrong ones.
 * Optional is meant for ONE job: a method's return type, to say "there might be no result".
 */
public class OptionalRightAndWrong {

    static final Map<String, String> EMAILS = Map.of("asha", "asha@example.com");

    static Optional<String> findEmail(String user) {
        return Optional.ofNullable(EMAILS.get(user));            // the map returns null for an unknown user
    }

    static String greet(Optional<String> name) {
        return "Hello " + name.orElse("guest");
    }

    public static void main(String[] args) {
        System.out.println("RIGHT 1: return Optional from a lookup instead of null");
        System.out.println("   findEmail(\"asha\") = " + findEmail("asha") + ", findEmail(\"ben\") = " + findEmail("ben"));

        System.out.println("RIGHT 2: transform with map(), give a default with orElse() - no if/else");
        System.out.println("   " + findEmail("asha").map(String::toUpperCase).orElse("NO EMAIL")
                + " | " + findEmail("ben").map(String::toUpperCase).orElse("NO EMAIL"));

        System.out.println("RIGHT 3: orElseThrow() when 'not found' is a real error");
        try {
            findEmail("ben").orElseThrow(() -> new IllegalArgumentException("no email for ben"));
        } catch (IllegalArgumentException e) {
            System.out.println("   threw a clear error: " + e.getMessage());
        }

        System.out.println("WRONG 1: get() without checking");
        try {
            findEmail("ben").get();
        } catch (NoSuchElementException e) {
            System.out.println("   NoSuchElementException: " + e.getMessage() + "  (use orElse / orElseThrow / ifPresent instead)");
        }

        System.out.println("WRONG 2: Optional.of(null)");
        try {
            Optional.of(EMAILS.get("ben"));
        } catch (NullPointerException e) {
            System.out.println("   NullPointerException  (of() rejects null; use ofNullable() when the value may be null)");
        }

        System.out.println("WRONG 3: Optional as a method parameter");
        System.out.println("   " + greet(Optional.of("Asha")) + " | " + greet(Optional.empty()));
        try {
            greet(null);                                         // the Optional itself can still be null!
        } catch (NullPointerException e) {
            System.out.println("   greet(null) -> NullPointerException  (callers must wrap values, and null still sneaks in; use overloads or a plain nullable parameter)");
        }
    }
}
