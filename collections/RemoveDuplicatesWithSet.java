package collections;

//Author @dsa.java.hub
public class RemoveDuplicatesWithSet {

    static int[] removeDuplicates(int[] arr) {
        java.util.Set<Integer> seen = new java.util.LinkedHashSet<>();
        for (int num : arr) {
            seen.add(num);
        }
        int[] result = new int[seen.size()];
        int i = 0;
        for (int num : seen) {
            result[i++] = num;
        }
        return result;
    }

    public static void main(String[] args) {
        int[] arr = {4, 2, 4, 1, 2, 7, 1, 9};
        System.out.println("Before: " + java.util.Arrays.toString(arr));
        System.out.println("After:  " + java.util.Arrays.toString(removeDuplicates(arr)));
    }
}
