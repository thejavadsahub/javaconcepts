package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Rate limiting: at most 4 requests per 4 seconds, fixed window vs sliding window.
 * The same request times repeat every 12 seconds, so the pattern is easy to compare.
 */
public class RateLimiterDemo {

    static final int LIMIT = 4;
    static final double WINDOW = 4.0;

    /** Counts requests inside fixed 4 s blocks (0-4, 4-8, ...). The counter resets at every block edge. */
    static class FixedWindow {
        long currentBlock = -1;
        int count;

        boolean allow(double time) {
            long block = (long) Math.floor(time / WINDOW);
            if (block != currentBlock) {
                currentBlock = block;
                count = 0;
            }
            if (count < LIMIT) {
                count++;
                return true;
            }
            return false;
        }
    }

    /** Remembers the time of every accepted request and only counts those from the last 4 seconds. */
    static class SlidingWindow {
        final Deque<Double> acceptedTimes = new ArrayDeque<>();

        boolean allow(double time) {
            while (!acceptedTimes.isEmpty() && acceptedTimes.peekFirst() <= time - WINDOW) {
                acceptedTimes.pollFirst();               // too old, it no longer counts
            }
            if (acceptedTimes.size() < LIMIT) {
                acceptedTimes.addLast(time);
                return true;
            }
            return false;
        }
    }

    public static void main(String[] args) {
        double[] oneCycle = {3.2, 3.4, 3.6, 3.8, 4.1, 4.3, 4.5, 4.7, 4.9, 8.6, 9.8, 10.9};
        FixedWindow fixed = new FixedWindow();
        SlidingWindow sliding = new SlidingWindow();

        for (int cycle = 0; cycle < 3; cycle++) {
            StringBuilder fixedResult = new StringBuilder();
            StringBuilder slidingResult = new StringBuilder();
            int fixedAcceptedInBurst = 0;

            for (double offset : oneCycle) {
                double time = cycle * 12 + offset;
                boolean fixedOk = fixed.allow(time);
                boolean slidingOk = sliding.allow(time);
                fixedResult.append(fixedOk ? "Y" : "n");
                slidingResult.append(slidingOk ? "Y" : "n");
                if (offset >= 3.2 && offset <= 4.7 && fixedOk) fixedAcceptedInBurst++;
            }
            System.out.println("cycle " + cycle + "  fixed=" + fixedResult + "  sliding=" + slidingResult
                    + "  fixed accepted in [3.2,4.7]=" + fixedAcceptedInBurst);
        }
    }
}
