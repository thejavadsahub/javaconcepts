package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Saga pattern: one business action across several services, without a distributed transaction.
 * Food order: 1) create the order, 2) charge the payment, 3) the restaurant accepts.
 * Each step is a local transaction in its own service. If a later step fails, the steps that already
 * succeeded are undone by COMPENSATING actions, in reverse order (a refund is not a rollback: the
 * money really was charged first, then paid back).
 */
public class SagaPattern {

    interface Step {
        String name();

        boolean run();

        String compensation();
    }

    record Simple(String name, boolean succeeds, String compensation) implements Step {

        public boolean run() {
            return succeeds;
        }
    }

    static void runSaga(String title, boolean restaurantAccepts) {
        System.out.println(title);
        Step[] steps = {
                new Simple("create order (PENDING)", true, "cancel the order (CANCELLED)"),
                new Simple("charge payment of 450", true, "refund payment of 450"),
                new Simple("restaurant accepts", restaurantAccepts, "nothing to undo")};

        Deque<Step> done = new ArrayDeque<>();
        for (Step step : steps) {
            if (step.run()) {
                System.out.println("  OK     " + step.name());
                done.push(step);
            } else {
                System.out.println("  FAILED " + step.name() + "  -> start compensating, newest step first");
                while (!done.isEmpty()) {
                    System.out.println("  UNDO   " + done.pop().compensation());
                }
                System.out.println("  final state: order CANCELLED, customer refunded");
                return;
            }
        }
        System.out.println("  final state: order CONFIRMED");
    }

    public static void main(String[] args) {
        runSaga("Happy path:", true);
        System.out.println();
        runSaga("Payment OK, restaurant rejects:", false);
    }
}
