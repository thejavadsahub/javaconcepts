package collections;

//Author @dsa.java.hub
public class SetOverview {

    public static void main(String[] args) {
        String[] input = {"banana", "apple", "cherry", "apple", "date"};

        java.util.Set<String> hashSet = new java.util.HashSet<>(java.util.Arrays.asList(input));
        java.util.Set<String> linkedHashSet = new java.util.LinkedHashSet<>(java.util.Arrays.asList(input));
        java.util.Set<String> treeSet = new java.util.TreeSet<>(java.util.Arrays.asList(input));

        System.out.println("HashSet (no order guarantee):    " + hashSet);
        System.out.println("LinkedHashSet (insertion order): " + linkedHashSet);
        System.out.println("TreeSet (sorted order):          " + treeSet);
    }
}
