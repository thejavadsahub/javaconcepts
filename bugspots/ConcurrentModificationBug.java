package bugspots;

//Author @dsa.java.hub
//Spot the bug 👀
public class ConcurrentModificationBug {

    public static void main(String[] args) {
        java.util.List<String> names = new java.util.ArrayList<>(java.util.List.of("Alice", "Bob", "Charlie", "Dave"));

        for (String name : names) {
            if (name.equals("Bob")) {
                names.remove(name); // BUG: modifying the list while iterating it
            }
        }

        System.out.println(names);
    }
}
