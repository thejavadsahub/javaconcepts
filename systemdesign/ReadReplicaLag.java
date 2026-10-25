package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.List;

/**
 * Read replica lag. Writes go to the primary database; a read replica copies them a little later.
 * Here the replica is 300 ms behind. A user places an order and immediately opens "My Orders" on a
 * page that reads from the replica: the list is empty, as if the order was lost.
 *
 * Fix: read-your-writes. Remember when each user last wrote and, for a short time after that,
 * send that user's reads to the primary. Everyone else keeps using the replica.
 * All times are simulated milliseconds, so the output is the same on every run.
 */
public class ReadReplicaLag {

    static final int REPLICA_LAG_MILLIS = 300;
    static final int STICKY_MILLIS = 1000;           // after a write, read from the primary for this long

    record Write(String order, int time) { }

    static final List<Write> primary = new ArrayList<>();

    static List<String> readPrimary(int now) {
        List<String> orders = new ArrayList<>();
        for (Write w : primary) if (w.time() <= now) orders.add(w.order());
        return orders;
    }

    static List<String> readReplica(int now) {
        List<String> orders = new ArrayList<>();
        for (Write w : primary) if (w.time() + REPLICA_LAG_MILLIS <= now) orders.add(w.order());   // copied after the lag
        return orders;
    }

    /** Chooses where to read from; with readYourWrites on, a user who just wrote reads from the primary. */
    static List<String> myOrders(int now, int lastWriteAt, boolean readYourWrites) {
        boolean justWrote = lastWriteAt >= 0 && now - lastWriteAt < STICKY_MILLIS;
        return readYourWrites && justWrote ? readPrimary(now) : readReplica(now);
    }

    static void run(String title, boolean readYourWrites) {
        System.out.println(title);
        primary.clear();
        primary.add(new Write("order #1001", 0));                    // t = 0 ms: the order is placed on the primary
        System.out.printf("  %-10s order #1001 placed on the primary%n", "t=0 ms");
        for (int now : new int[]{100, 250, 400, 2500}) {
            List<String> shown = myOrders(now, 0, readYourWrites);
            String note = shown.isEmpty() ? "  <- 'My Orders' is empty, where is my order?!" : "";
            System.out.printf("  %-10s My Orders shows %s%s%n", "t=" + now + " ms", shown, note);
        }
    }

    public static void main(String[] args) {
        System.out.println("Replica lag = " + REPLICA_LAG_MILLIS + " ms");
        run("Reads always go to the replica:", false);
        System.out.println();
        run("Read-your-writes (reads go to the primary for " + STICKY_MILLIS + " ms after a write):", true);
    }
}
