package collections;

//Author @dsa.java.hub
public class FirstNonRepeatingChar {

    static Character firstNonRepeating(String s) {
        java.util.Map<Character, Integer> counts = new java.util.LinkedHashMap<>();
        for (char c : s.toCharArray()) {
            counts.put(c, counts.getOrDefault(c, 0) + 1);
        }
        for (java.util.Map.Entry<Character, Integer> entry : counts.entrySet()) {
            if (entry.getValue() == 1) {
                return entry.getKey();
            }
        }
        return null;
    }

    public static void main(String[] args) {
        String s = "swiss";
        System.out.println("First non-repeating char in \"" + s + "\": " + firstNonRepeating(s));
    }
}
