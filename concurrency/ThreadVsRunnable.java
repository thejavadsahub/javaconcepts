package concurrency;

//Author @dsa.java.hub
public class ThreadVsRunnable {

    // Approach 1: extend Thread
    static class MyThread extends Thread {
        MyThread(String name) {
            super(name);
        }

        @Override
        public void run() {
            System.out.println(getName() + " says hi (extends Thread)");
        }
    }

    // Approach 2: implement Runnable
    static class MyTask implements Runnable {
        @Override
        public void run() {
            System.out.println(Thread.currentThread().getName() + " says hi (implements Runnable)");
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread first = new MyThread("thread-A");
        Thread second = new Thread(new MyTask(), "thread-B");

        // join() before starting the next one keeps the output order deterministic
        first.start();
        first.join();
        second.start();
        second.join();

        System.out.println("Both threads finished");
    }
}
