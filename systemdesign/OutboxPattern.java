package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.List;

/**
 * Outbox pattern: saving an order AND telling other services about it.
 *
 * Dual write: save the order in the database, then publish an event to the message broker. These are
 * two different systems, so one can succeed while the other fails. If the broker is down, the order
 * exists but the event is lost and the inventory service never hears about it.
 *
 * Outbox: write the order and an "outbox" row in the SAME database transaction (both or neither).
 * A separate relay reads unsent outbox rows and publishes them, retrying until the broker accepts.
 * The event may be delivered more than once, so consumers must handle duplicates (see IdempotencyDemo).
 */
public class OutboxPattern {

    static class Broker {
        boolean up = true;
        final List<String> events = new ArrayList<>();

        void publish(String event) {
            if (!up) throw new IllegalStateException("broker is down");
            events.add(event);
        }
    }

    static class Database {
        final List<String> orders = new ArrayList<>();
        final List<String[]> outbox = new ArrayList<>();          // each row: {event, "NEW" or "SENT"}
    }

    static void dualWrite() {
        System.out.println("1) Dual write (save the order, then publish)");
        Database db = new Database();
        Broker broker = new Broker();
        broker.up = false;                                        // the broker is down at this moment

        db.orders.add("order #1");
        System.out.println("   saved order #1 in the database");
        try {
            broker.publish("OrderPlaced #1");
        } catch (IllegalStateException e) {
            System.out.println("   publish failed: " + e.getMessage());
        }
        System.out.println("   result: orders in DB = " + db.orders.size() + ", events in broker = " + broker.events.size()
                + "   <- the order exists but the event is LOST");
    }

    static void outbox() {
        System.out.println("2) Outbox (order + outbox row in one transaction, a relay publishes later)");
        Database db = new Database();
        Broker broker = new Broker();
        broker.up = false;

        db.orders.add("order #1");                                // both writes are one transaction: both or neither
        db.outbox.add(new String[]{"OrderPlaced #1", "NEW"});
        System.out.println("   saved order #1 and outbox row 'OrderPlaced #1' in ONE transaction");

        for (int attempt = 1; attempt <= 2; attempt++) {
            if (attempt == 2) {
                broker.up = true;
                System.out.println("   broker is back up");
            }
            for (String[] row : db.outbox) {
                if (!row[1].equals("NEW")) continue;
                try {
                    broker.publish(row[0]);
                    row[1] = "SENT";
                    System.out.println("   relay attempt " + attempt + ": published '" + row[0] + "', row marked SENT");
                } catch (IllegalStateException e) {
                    System.out.println("   relay attempt " + attempt + ": " + e.getMessage() + ", row stays NEW and will be retried");
                }
            }
        }
        System.out.println("   result: orders in DB = " + db.orders.size() + ", events in broker = " + broker.events.size()
                + "   <- the event was delivered, just a bit later");
    }

    public static void main(String[] args) {
        dualWrite();
        System.out.println();
        outbox();
    }
}
