package concurrency;

//Author @dsa.java.hub
//Spot the bug 👀
public class RaceConditionDemo {

    static class Counter {
        private int count = 0;

        void increment() { // BUG: no synchronization, count++ is read + add + write, not one atomic step
            count++;
        }

        int get() {
            return count;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        int perThread = 1_000_000;
        Counter counter = new Counter();

        Runnable task = () -> {
            for (int i = 0; i < perThread; i++) {
                counter.increment();
            }
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        System.out.println("Expected: " + (2 * perThread));
        System.out.println("Actual:   " + counter.get());
        System.out.println("Match:    " + (counter.get() == 2 * perThread));
    }
}
