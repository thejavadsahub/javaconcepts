package memory;

//Author @dsa.java.hub
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * G1 vs ZGC: the same workload, two garbage collectors, real pause times.
 *
 * This program starts the workload twice in a fresh JVM, once with -XX:+UseG1GC and once with
 * -XX:+UseZGC, reads each JVM's GC log (-Xlog:gc*) and adds up the "Pause" lines.
 * G1 stops the application for a few milliseconds on every young collection. ZGC does almost all
 * of its work while the application keeps running, so its stop-the-world pauses are tiny.
 * (ZGC only prints its pauses with -Xlog:gc*, not with plain -Xlog:gc. Each ZGC cycle has 3 very short
 * pauses: Mark Start, Mark End and Relocate Start, so its pause count is 3 per collection.)
 * The pause times are real, so they differ per machine and per run, but the gap is large every time.
 */
public class G1VsZgcPauses {

    /** The workload: 3 million short-lived 1 KB arrays while about 100 MB stays alive. */
    static void workload() {
        Map<Integer, byte[]> alive = new HashMap<>();
        Random random = new Random(1);
        for (int i = 0; i < 3_000_000; i++) {
            alive.put(random.nextInt(100_000), new byte[1024]);   // replacing an entry turns the old array into garbage
        }
        System.out.println("workload finished, " + alive.size() + " arrays alive");
    }

    static List<Double> pausesInMillis(String gcFlag) throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process process = new ProcessBuilder(java, gcFlag, "-Xmx1g", "-Xlog:gc*",
                "-cp", System.getProperty("java.class.path"), G1VsZgcPauses.class.getName(), "workload")
                .redirectErrorStream(true)
                .start();

        Pattern pauseLine = Pattern.compile("Pause .*?(\\d+\\.\\d+)ms\\s*$");   // e.g. "... Pause Young (Normal) ... 5.402ms"
        List<Double> pauses = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Matcher matcher = pauseLine.matcher(line);
                if (matcher.find()) pauses.add(Double.parseDouble(matcher.group(1)));
            }
        }
        process.waitFor();
        return pauses;
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("workload")) {
            workload();
            return;
        }

        System.out.println("Same workload in a 1 GB heap, pauses read from -Xlog:gc*:");
        String[][] collectors = {{"G1", "-XX:+UseG1GC"}, {"ZGC", "-XX:+UseZGC"}};
        for (String[] collector : collectors) {
            List<Double> pauses = pausesInMillis(collector[1]);
            double longest = pauses.stream().mapToDouble(Double::doubleValue).max().orElse(0);
            double total = pauses.stream().mapToDouble(Double::doubleValue).sum();
            double average = pauses.isEmpty() ? 0 : total / pauses.size();
            System.out.printf("%-4s %3d pauses | longest %7.3f ms | average %7.3f ms | total %8.2f ms%n",
                    collector[0], pauses.size(), longest, average, total);
        }
    }
}
