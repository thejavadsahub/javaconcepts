package concurrency;

//Author @dsa.java.hub
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Virtual threads (Java 21) vs platform threads.
 * 1,000 tasks that each block for 100 ms, like a database call.
 * A fixed pool of 10 platform threads can only run 10 blocked tasks at once, so it needs about
 * 1,000 / 10 x 100 ms = 10 seconds. With one virtual thread per task, waiting is cheap and all
 * the tasks wait at the same time. The milliseconds differ per machine, the gap does not.
 */
public class VirtualThreadsDemo {

    static long millisToRun(ExecutorService executor, int tasks) throws Exception {
        long start = System.nanoTime();
        try (executor) {                                      // close() waits until every task has finished
            for (int i = 0; i < tasks; i++) {
                executor.submit(() -> {
                    Thread.sleep(100);                        // pretend this is a blocking database call
                    return 0;
                });
            }
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    public static void main(String[] args) throws Exception {
        int tasks = 1000;
        long platform = millisToRun(Executors.newFixedThreadPool(10), tasks);
        long virtual = millisToRun(Executors.newVirtualThreadPerTaskExecutor(), tasks);

        System.out.println("platform pool (10 threads): " + platform + " ms");
        System.out.println("virtual thread per task  : " + virtual + " ms");

        Thread sample = Thread.ofVirtual().unstarted(() -> { });
        System.out.println("isVirtual=" + sample.isVirtual());
    }
}
