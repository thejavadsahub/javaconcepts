package collections;

//Author @dsa.java.hub
public class MapOverview {

    public static void main(String[] args) {
        String[] keys = {"banana", "apple", "cherry", "date"};

        java.util.Map<String, Integer> hashMap = new java.util.HashMap<>();
        java.util.Map<String, Integer> linkedHashMap = new java.util.LinkedHashMap<>();
        java.util.Map<String, Integer> treeMap = new java.util.TreeMap<>();

        for (int i = 0; i < keys.length; i++) {
            hashMap.put(keys[i], i);
            linkedHashMap.put(keys[i], i);
            treeMap.put(keys[i], i);
        }

        System.out.println("HashMap (no order guarantee):    " + hashMap);
        System.out.println("LinkedHashMap (insertion order): " + linkedHashMap);
        System.out.println("TreeMap (sorted by key):         " + treeMap);
    }
}
