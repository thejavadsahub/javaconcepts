package concurrency;

//Author @dsa.java.hub
import java.lang.management.ManagementFactory;

/**
 * Deadlock and the lock-ordering fix.
 * Two threads each need both locks A and B. If they take them in OPPOSITE order, each can end up
 * holding one lock while waiting forever for the other. If every thread takes them in the SAME
 * order (A then B), a deadlock is impossible.
 */
public class DeadlockDemo {

    static final Object LOCK_A = new Object();
    static final Object LOCK_B = new Object();

    static Thread worker(String name, Object first, Object second) {
        return new Thread(() -> {
            synchronized (first) {
                pause(100);                                   // give the other thread time to grab its first lock
                synchronized (second) {
                    System.out.println(name + " got both locks");
                }
            }
        }, name);
    }

    static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static void run(String label, Object t1First, Object t1Second, Object t2First, Object t2Second) throws Exception {
        Thread t1 = worker("T1", t1First, t1Second);
        Thread t2 = worker("T2", t2First, t2Second);
        t1.setDaemon(true);                                   // daemon threads: a stuck pair cannot keep the JVM alive
        t2.setDaemon(true);
        t1.start();
        pause(20);                                            // T1 takes its first lock before T2 starts, so the output order is stable
        t2.start();
        t1.join(2000);
        t2.join(2000);

        long[] deadlocked = ManagementFactory.getThreadMXBean().findDeadlockedThreads();
        System.out.println(label + ": T1 alive=" + t1.isAlive() + " T2 alive=" + t2.isAlive()
                + " deadlocked threads=" + (deadlocked == null ? 0 : deadlocked.length));
    }

    public static void main(String[] args) throws Exception {
        run("same order A->B", LOCK_A, LOCK_B, LOCK_A, LOCK_B);
        run("opposite order  ", LOCK_A, LOCK_B, LOCK_B, LOCK_A);
    }
}
