package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * CQRS: Command Query Responsibility Segregation.
 *
 * Commands (place an order) go to a WRITE model; queries (show my orders) go to a separate READ
 * model that is kept up to date by events. Because the two sides are separate, each one can break
 * without taking the other down:
 *  - read database down  -> customers can still place orders, events wait in the queue, and the
 *    read side catches up when it comes back;
 *  - write database down -> the order page still shows the existing orders, only new orders are refused.
 */
public class CqrsDemo {

    static boolean writeDbUp = true;
    static boolean readDbUp = true;
    static final List<String> writeModel = new ArrayList<>();         // the source of truth (normalized rows)
    static final List<String> readModel = new ArrayList<>();          // ready-made summaries for the order page
    static final Deque<String> eventQueue = new ArrayDeque<>();       // events waiting to be applied to the read model

    static String placeOrder(String order) {                           // COMMAND
        if (!writeDbUp) return "REFUSED (write database is down)";
        writeModel.add(order);
        eventQueue.add(order);
        project();
        return "accepted";
    }

    static void project() {                                            // applies events to the read model when it is up
        while (readDbUp && !eventQueue.isEmpty()) {
            readModel.add(eventQueue.poll() + " [summary]");
        }
    }

    static String myOrders() {                                         // QUERY
        return readDbUp ? readModel.toString() : "UNAVAILABLE (read database is down)";
    }

    static void status(String step) {
        System.out.printf("%-34s writes=%s reads=%s%n", step, writeModel, myOrders());
    }

    public static void main(String[] args) {
        System.out.println("placeOrder(order-1): " + placeOrder("order-1"));
        System.out.println("placeOrder(order-2): " + placeOrder("order-2"));
        status("normal day");

        System.out.println();
        readDbUp = false;
        System.out.println("-- the READ database goes down --");
        System.out.println("placeOrder(order-3): " + placeOrder("order-3") + "   (events waiting: " + eventQueue.size() + ")");
        status("orders still accepted");

        readDbUp = true;
        project();
        System.out.println("-- the read database is back, it applies the waiting events --");
        status("read side caught up");

        System.out.println();
        writeDbUp = false;
        System.out.println("-- the WRITE database goes down --");
        System.out.println("placeOrder(order-4): " + placeOrder("order-4"));
        status("order page still works");
    }
}
