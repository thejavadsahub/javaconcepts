package fundamentals;

//Author @dsa.java.hub

/**
 * String + in a loop vs StringBuilder.
 *
 * Strings are immutable, so every "s += x" builds a brand-new String and copies all the old characters
 * into it: n appends copy about n^2 / 2 characters, so doubling n makes the loop roughly 4x slower.
 * StringBuilder keeps one growing buffer, so doubling n only doubles the time.
 * These are real timings from your machine (after a warm-up), so the exact milliseconds change per run,
 * but the gap between the two columns is large every time.
 */
public class StringConcatBenchmark {

    static int withPlus(int n) {
        String s = "";
        for (int i = 0; i < n; i++) {
            s += "x";                                  // a new String every time
        }
        return s.length();
    }

    static int withBuilder(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append("x");                            // the same buffer every time
        }
        return sb.toString().length();
    }

    static long millis(Runnable work) {
        long start = System.nanoTime();
        work.run();
        return (System.nanoTime() - start) / 1_000_000;
    }

    public static void main(String[] args) {
        withPlus(5_000);                               // warm-up, so the JIT compiler has already done its work
        withBuilder(5_000);

        for (int n : new int[]{50_000, 100_000}) {
            int[] lengths = new int[2];
            long plusMillis = millis(() -> lengths[0] = withPlus(n));
            long builderMillis = millis(() -> lengths[1] = withBuilder(n));
            System.out.printf("N=%,d: String + in a loop %,5d ms | StringBuilder %d ms | same result: %s%n",
                    n, plusMillis, builderMillis, lengths[0] == lengths[1]);
        }
    }
}
