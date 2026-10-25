package memory;

//Author @dsa.java.hub

/**
 * JIT warm-up: the first call of a method is slow, the 10,000th is fast.
 * The JVM starts by INTERPRETING bytecode. It counts how often each method and loop runs, and when
 * something is "hot" the JIT compiler translates it to optimized machine code. So early calls pay for
 * interpreting (and for compiling), later calls run the fast compiled version.
 * These are real timings from your machine: the numbers change per run and machine,
 * but call 1 is always far slower than call 10,000.
 */
public class JitWarmupDemo {

    static double work(int[] data) {
        double sum = 0;
        for (int value : data) {
            sum += Math.sqrt(value);
        }
        return sum;
    }

    public static void main(String[] args) {
        int[] data = new int[50_000];
        for (int i = 0; i < data.length; i++) data[i] = i;

        int calls = 10_000;
        long[] nanos = new long[calls];
        double checksum = 0;                                     // using the result stops the JIT from skipping the work
        for (int call = 0; call < calls; call++) {
            long start = System.nanoTime();
            checksum += work(data);
            nanos[call] = System.nanoTime() - start;
        }

        for (int call : new int[]{1, 10, 100, 1_000, 10_000}) {
            System.out.printf("call %,6d: %,9d microseconds%n", call, nanos[call - 1] / 1_000);
        }
        long firstTen = 0;
        long lastTen = 0;
        for (int i = 0; i < 10; i++) {
            firstTen += nanos[i];
            lastTen += nanos[calls - 1 - i];
        }
        System.out.printf("average of the first 10 calls: %,d microseconds | average of the last 10 calls: %,d microseconds%n",
                firstTen / 10 / 1_000, lastTen / 10 / 1_000);
        System.out.println("(checksum " + (long) checksum + ")");
    }
}
