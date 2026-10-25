package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.List;

/**
 * Message queue in a traffic spike. The same 2 workers (1.8 s per order) handle the same orders twice:
 * once with direct calls (a busy server drops the order) and once with a FIFO queue in front.
 */
public class MessageQueueSim {

    static final double SECONDS_PER_ORDER = 1.8;

    public static void main(String[] args) {
        List<Double> arrivals = new ArrayList<>(List.of(0.3, 2.0));
        for (int i = 0; i < 8; i++) arrivals.add(3.4 + 0.22 * i);      // the spike: 8 orders in under 2 seconds
        arrivals.addAll(List.of(7.0, 9.5, 12.0, 14.5));

        // 1) No queue: an order that arrives while both workers are busy is lost.
        double[] workerFreeAt = {-9, -9};
        int lost = 0;
        int done = 0;
        for (double arrival : arrivals) {
            double t = arrival + 0.5;
            int worker = workerFreeAt[0] <= t ? 0 : workerFreeAt[1] <= t ? 1 : -1;
            if (worker < 0) {
                lost++;
            } else {
                workerFreeAt[worker] = t + SECONDS_PER_ORDER;
                done++;
            }
        }
        System.out.println("orders=" + arrivals.size() + "  no queue: done=" + done + " lost=" + lost);

        // 2) With a queue: orders wait in line until a worker is free.
        double[] queueWorkerFreeAt = {-9, -9};
        List<double[]> waits = new ArrayList<>();          // each entry: {time it joined the queue, time work started}
        double maxWait = 0;
        for (double arrival : arrivals) {
            double joined = arrival + 0.4;
            int worker = queueWorkerFreeAt[0] <= queueWorkerFreeAt[1] ? 0 : 1;
            double started = Math.max(joined, queueWorkerFreeAt[worker]);
            queueWorkerFreeAt[worker] = started + SECONDS_PER_ORDER;
            maxWait = Math.max(maxWait, started - joined);
            waits.add(new double[]{joined, started});
        }

        int maxWaiting = 0;
        for (double[] order : waits) {
            int waitingNow = 0;                            // orders in the queue at the moment this one joined
            for (double[] other : waits) {
                if (other[0] <= order[0] && other[1] > order[0]) waitingNow++;
            }
            maxWaiting = Math.max(maxWaiting, waitingNow);
        }
        System.out.printf("queue: done=%d lost=0 maxWaiting=%d maxWait=%.2fs%n", waits.size(), maxWaiting, maxWait);
    }
}
