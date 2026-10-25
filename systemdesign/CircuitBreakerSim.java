package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/**
 * Circuit breaker. A request goes out every 0.5 s. The payment service is down from 3.0 s to 9.0 s.
 * A healthy reply takes 0.3 s, a request to the dead service hangs until the 1.5 s timeout.
 *
 * Breaker rules: OPEN after 3 failures in a row, stay OPEN for 4 s, then HALF_OPEN (try again);
 * the first success while HALF_OPEN closes the breaker.
 */
public class CircuitBreakerSim {

    enum State { CLOSED, OPEN, HALF_OPEN }

    /** A request in flight: when it finishes and whether it succeeded. */
    record Call(double finishesAt, boolean success) { }

    static final double STEP = 0.5;
    static final double TIMEOUT = 1.5;
    static final double HEALTHY_REPLY = 0.3;
    static final double OPEN_FOR = 4.0;
    static final double END = 13;

    static boolean serviceDown(double t) {
        return t >= 3.0 && t < 9.0;
    }

    public static void main(String[] args) {
        // 1) No breaker: every request to the dead service waits for the full timeout.
        int hung = 0;
        double wasted = 0;
        int maxStuck = 0;
        List<double[]> stuck = new ArrayList<>();                 // {start, end} of each hanging request
        for (double t = 0; t < END; t += STEP) {
            if (serviceDown(t)) {
                hung++;
                wasted += TIMEOUT;
                stuck.add(new double[]{t, t + TIMEOUT});
            }
            final double now = t;
            int stuckNow = (int) stuck.stream().filter(s -> s[0] <= now && now < s[1]).count();
            maxStuck = Math.max(maxStuck, stuckNow);
        }
        System.out.printf("no breaker: %d requests hang %.1fs each, %.1fs wasted, up to %d threads stuck%n",
                hung, TIMEOUT, wasted, maxStuck);

        // 2) With a breaker.
        State state = State.CLOSED;
        int failuresInARow = 0;
        double openedAt = 0;
        int breakerHung = 0;
        int failedFast = 0;
        List<String> transitions = new ArrayList<>();
        List<Call> inFlight = new ArrayList<>();

        for (double t = 0; t < END; t += STEP) {
            // first, handle every call that has finished by now
            inFlight.sort(Comparator.comparingDouble(Call::finishesAt));
            Iterator<Call> it = inFlight.iterator();
            while (it.hasNext()) {
                Call call = it.next();
                if (call.finishesAt() > t) break;
                it.remove();
                if (call.success()) {
                    failuresInARow = 0;
                    if (state == State.HALF_OPEN) {
                        state = State.CLOSED;
                        transitions.add(String.format("%.1f CLOSED", call.finishesAt()));
                    }
                } else {
                    failuresInARow++;
                    boolean shouldOpen = state == State.HALF_OPEN || failuresInARow >= 3;
                    if (shouldOpen && state != State.OPEN) {
                        state = State.OPEN;
                        openedAt = call.finishesAt();
                        transitions.add(String.format("%.1f OPEN", call.finishesAt()));
                    }
                }
            }

            if (state == State.OPEN && t >= openedAt + OPEN_FOR) {
                state = State.HALF_OPEN;
                transitions.add(String.format("%.1f HALF_OPEN", t));
            }
            if (state == State.OPEN) {
                failedFast++;                                      // answered instantly with a fallback
                continue;
            }
            if (serviceDown(t)) {
                breakerHung++;
                inFlight.add(new Call(t + TIMEOUT, false));
            } else {
                inFlight.add(new Call(t + HEALTHY_REPLY, true));
            }
        }
        System.out.printf("breaker: %d hang, %d fail fast (instant fallback), transitions %s%n",
                breakerHung, failedFast, transitions);
    }
}
