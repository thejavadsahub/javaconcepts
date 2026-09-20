package functional;

//Author @dsa.java.hub
public class OptionalClassDemo {

    static final java.util.Map<Integer, String> USERS = java.util.Map.of(1, "Asha", 2, "Ben");

    static java.util.Optional<String> findUser(int id) {
        return java.util.Optional.ofNullable(USERS.get(id));
    }

    public static void main(String[] args) {
        java.util.Optional<String> found = findUser(1);
        System.out.println("Present -> isPresent(): " + found.isPresent());
        found.ifPresent(name -> System.out.println("Present -> ifPresent(): " + name));
        System.out.println("Present -> get():       " + found.get());

        java.util.Optional<String> missing = findUser(99);
        System.out.println("Empty   -> isPresent(): " + missing.isPresent());
        System.out.println("Empty   -> orElse():    " + missing.orElse("Guest"));
        System.out.println("Empty   -> orElseGet(): " + missing.orElseGet(() -> "Generated guest"));

        try {
            USERS.get(99).toUpperCase(); // plain null flows straight into a method call
        } catch (NullPointerException e) {
            System.out.println("Plain null   -> NullPointerException");
        }
        System.out.println("With Optional -> " + findUser(99).map(String::toUpperCase).orElse("NO USER"));
    }
}
