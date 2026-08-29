package quicktips;

//Author @dsa.java.hub
public class ListVsSetVsMap {

    public static void main(String[] args) {
        java.util.List<String> list = java.util.List.of("apple", "banana", "apple");
        System.out.println("List (ordered, allows duplicates): " + list);

        java.util.Set<String> set = new java.util.HashSet<>(list);
        System.out.println("Set (unique elements only):        " + set);

        java.util.Map<String, Integer> map = new java.util.HashMap<>();
        map.put("apple", 1);
        map.put("banana", 2);
        System.out.println("Map (key-value pairs):              " + map);
    }
}
