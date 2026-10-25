package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.List;

/**
 * Polling vs WebSockets for a chat. Four messages arrive during a 12 s window.
 * Polling asks "anything new?" every 2 s (many answers are empty and every message waits for the next poll).
 * A WebSocket keeps one connection open and the server pushes each message the moment it arrives.
 */
public class PollingVsWebSocket {

    public static void main(String[] args) {
        double[] messageTimes = {1.1, 4.7, 5.3, 9.6};
        double pollEvery = 2.0;
        double window = 12.0;

        int polls = 0;
        int emptyPolls = 0;
        double totalWait = 0;
        int nextMessage = 0;
        List<String> waits = new ArrayList<>();

        for (double t = 0; t < window - 1e-9; t += pollEvery) {
            polls++;
            int received = 0;
            while (nextMessage < messageTimes.length && messageTimes[nextMessage] <= t) {
                double waited = t - messageTimes[nextMessage];       // the message sat on the server until this poll
                totalWait += waited;
                received++;
                waits.add(String.format("msg%d waited %.1fs", nextMessage + 1, waited));
                nextMessage++;
            }
            if (received == 0) emptyPolls++;
        }

        System.out.printf("POLLING every %.0fs: %d requests, %d empty, avg delay %.2fs  %s%n",
                pollEvery, polls, emptyPolls, totalWait / messageTimes.length, waits);
        System.out.printf("WEBSOCKET: 1 connection (1 handshake), %d pushes, 0 empty, delay = network only%n",
                messageTimes.length);
        System.out.printf("scale: 10,000 users polling every 2s = %,d requests/min; %.0f%% empty here%n",
                10000 * 30, 100.0 * emptyPolls / polls);
    }
}
