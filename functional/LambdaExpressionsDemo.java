package functional;

//Author @dsa.java.hub
public class LambdaExpressionsDemo {

    public static void main(String[] args) {
        java.util.List<String> byAnonymousClass = new java.util.ArrayList<>(java.util.List.of("Charlie", "Al", "Barbara", "Dee"));
        java.util.List<String> byLambda = new java.util.ArrayList<>(byAnonymousClass);

        // Traditional anonymous inner class
        byAnonymousClass.sort(new java.util.Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return Integer.compare(a.length(), b.length());
            }
        });

        // Same behavior as a lambda
        byLambda.sort((a, b) -> Integer.compare(a.length(), b.length()));

        System.out.println("Anonymous class: " + byAnonymousClass);
        System.out.println("Lambda:          " + byLambda);
        System.out.println("Same result:     " + byAnonymousClass.equals(byLambda));
    }
}
