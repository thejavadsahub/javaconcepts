package concurrency;

//Author @dsa.java.hub

/**
 * volatile and visibility.
 * A worker spins while a flag is true. After 1 second main sets the flag to false.
 *
 * Without volatile the JIT compiler is allowed to read the flag once and keep it in a register, so the
 * worker may never see the change and spins forever. With volatile every read goes to main memory, so
 * the worker stops within milliseconds. The exact numbers differ per machine; the contrast does not.
 */
public class VolatileVisibilityDemo {

    static boolean plainFlag = true;
    static volatile boolean volatileFlag = true;

    static void report(Thread worker, long writeTime) {
        if (worker.isAlive()) {
            System.out.println("worker STILL RUNNING 3 s later (never saw the write)");
        } else {
            System.out.println("worker stopped " + (System.nanoTime() - writeTime) / 1_000_000 + " ms after the write");
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("--- plain field: static boolean running ---");
        Thread plainWorker = new Thread(() -> {
            long spins = 0;
            while (plainFlag) {
                spins++;
            }
            System.out.println("worker stopped after " + spins + " spins");
        });
        plainWorker.setDaemon(true);                          // so a worker that never stops cannot keep the JVM alive
        plainWorker.start();
        Thread.sleep(1000);
        plainFlag = false;
        long writeTime = System.nanoTime();
        System.out.println("main: running = false");
        plainWorker.join(3000);
        report(plainWorker, writeTime);

        System.out.println("--- volatile field: static volatile boolean running ---");
        Thread volatileWorker = new Thread(() -> {
            long spins = 0;
            while (volatileFlag) {
                spins++;
            }
            System.out.println("worker stopped after " + spins + " spins");
        });
        volatileWorker.setDaemon(true);
        volatileWorker.start();
        Thread.sleep(1000);
        volatileFlag = false;
        writeTime = System.nanoTime();
        System.out.println("main: running = false");
        volatileWorker.join(3000);
        report(volatileWorker, writeTime);
    }
}
