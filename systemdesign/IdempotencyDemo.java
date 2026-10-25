package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Idempotency: the double-charge bug.
 * A client pays 500, the response is lost (timeout) and the client retries. Without an
 * Idempotency-Key the server charges twice. With a key it replays the saved response instead.
 */
public class IdempotencyDemo {

    static class PaymentServer {
        final List<Integer> ledger = new ArrayList<>();               // every charge that really happened
        final Map<String, String> savedResponses = new HashMap<>();   // Idempotency-Key -> first response

        String pay(int amount, String idempotencyKey) {
            if (idempotencyKey != null && savedResponses.containsKey(idempotencyKey)) {
                return savedResponses.get(idempotencyKey) + " (replayed)";    // same key: do NOT charge again
            }
            ledger.add(amount);
            String response = "200 OK charge#" + ledger.size();
            if (idempotencyKey != null) savedResponses.put(idempotencyKey, response);
            return response;
        }
    }

    static void run(String idempotencyKey) {
        PaymentServer server = new PaymentServer();
        server.pay(500, idempotencyKey);                          // charged, but the response never reaches the client
        String retry = server.pay(500, idempotencyKey);           // the client retries the same request

        int total = server.ledger.stream().mapToInt(Integer::intValue).sum();
        String label = idempotencyKey == null ? "no key" : "Idempotency-Key " + idempotencyKey;
        System.out.printf("%-22s retry -> %-28s charges %s total %d%n", label, retry, server.ledger, total);
    }

    public static void main(String[] args) {
        run(null);
        run("a1b2");
    }
}
