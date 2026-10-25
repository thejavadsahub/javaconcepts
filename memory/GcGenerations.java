package memory;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.List;

/**
 * Java GC: the young generation (Eden + survivor spaces) and the old generation.
 * Most objects die young: this loop allocates 400,000 short-lived arrays and keeps only a few.
 * Each "Pause Young" line in the GC log shows the heap shrinking (for example 4M->1M) because the
 * short-lived objects are simply dropped. The few arrays that are kept survive several young
 * collections and are finally promoted to the old generation.
 *
 * Run it with GC logging to watch this happen (the pause times differ per machine):
 *     javac -d . memory/GcGenerations.java
 *     java -XX:+UseSerialGC -Xmn4m -XX:MaxTenuringThreshold=2 -Xlog:gc memory.GcGenerations
 * Without the flags it only prints the last line.
 */
public class GcGenerations {

    public static void main(String[] args) {
        List<byte[]> kept = new ArrayList<>();
        long sink = 0;

        for (int i = 0; i < 400_000; i++) {
            byte[] shortLived = new byte[256];                    // garbage right away: dies young
            sink += shortLived.length;

            if (i % 1000 == 0) {
                kept.add(new byte[4096]);                         // lives long enough to be promoted to the old generation
            }
            if (kept.size() > 150) {
                kept.subList(0, 100).clear();                     // old objects eventually become garbage too
            }
        }
        System.out.println("done " + sink + " kept=" + kept.size());
    }
}
