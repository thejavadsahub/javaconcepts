package collections;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * ArrayList vs LinkedList for get(i) and add(0, x).
 * Part 1 counts the work on a small list, part 2 times the same two operations on a big list.
 * The timings are a rough trend, not a benchmark: the exact milliseconds change on every run and machine.
 */
public class ArrayListVsLinkedList {

    public static void main(String[] args) {
        // Part 1: how much work is it on 10 elements?
        int size = 10;
        int index = 4;
        // LinkedList.get(i) starts from the nearer end: the head if i < size / 2, otherwise the tail.
        boolean fromHead = index < size / 2;
        int hops = fromHead ? index : size - 1 - index;
        System.out.println("get(" + index + ") with " + size + " elements: ArrayList = 1 index jump | LinkedList = "
                + hops + " hops from the " + (fromHead ? "head" : "tail") + " (" + index + " < " + size + "/2)");
        System.out.println("add(0, x) with " + size + " elements: ArrayList shifts " + size
                + " elements | LinkedList changes 2 links");

        // Part 2: the same two operations on 100,000 elements, 2,000 times each
        int n = 100_000;
        List<Integer> arrayList = new ArrayList<>();
        List<Integer> linkedList = new LinkedList<>();
        for (int i = 0; i < n; i++) {
            arrayList.add(i);
            linkedList.add(i);
        }

        long checksum = 0;                                   // using the results stops the JIT from skipping the work
        long start = System.nanoTime();
        for (int i = 0; i < 2000; i++) checksum += arrayList.get(n / 2);
        long arrayGet = System.nanoTime() - start;

        start = System.nanoTime();
        for (int i = 0; i < 2000; i++) checksum += linkedList.get(n / 2);
        long linkedGet = System.nanoTime() - start;

        start = System.nanoTime();
        for (int i = 0; i < 2000; i++) arrayList.add(0, i);
        long arrayAdd = System.nanoTime() - start;

        start = System.nanoTime();
        for (int i = 0; i < 2000; i++) linkedList.add(0, i);
        long linkedAdd = System.nanoTime() - start;

        System.out.printf("N=%d, 2000 ops each: get(middle) ArrayList %.2f ms vs LinkedList %.2f ms%n",
                n, arrayGet / 1e6, linkedGet / 1e6);
        System.out.printf("                    add(0,x)    ArrayList %.2f ms vs LinkedList %.2f ms  (checksum %d)%n",
                arrayAdd / 1e6, linkedAdd / 1e6, checksum % 7);
    }
}
