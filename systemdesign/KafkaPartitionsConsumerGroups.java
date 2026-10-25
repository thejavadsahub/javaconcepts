package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Kafka partitions and consumer groups.
 * A topic is split into partitions. Inside one consumer group each partition is read by exactly ONE
 * consumer, so the number of partitions is the limit of parallelism: with 6 partitions, a 7th or 8th
 * consumer has nothing to read and sits idle. Messages with the same key always land in the same
 * partition, which keeps the order of one user's events.
 * This is a plain-Java model of how a group's partitions are assigned (round robin); it uses no Kafka classes.
 */
public class KafkaPartitionsConsumerGroups {

    static final int PARTITIONS = 6;

    static Map<String, List<Integer>> assign(int consumerCount) {
        Map<String, List<Integer>> assignment = new LinkedHashMap<>();
        for (int c = 1; c <= consumerCount; c++) assignment.put("consumer-" + c, new ArrayList<>());
        List<String> names = new ArrayList<>(assignment.keySet());
        for (int partition = 0; partition < PARTITIONS; partition++) {
            assignment.get(names.get(partition % consumerCount)).add(partition);
        }
        return assignment;
    }

    static void show(int consumerCount) {
        System.out.println(PARTITIONS + " partitions, " + consumerCount + " consumers in the group:");
        int idle = 0;
        for (Map.Entry<String, List<Integer>> entry : assign(consumerCount).entrySet()) {
            if (entry.getValue().isEmpty()) {
                idle++;
                System.out.println("  " + entry.getKey() + " -> IDLE (no partition left)");
            } else {
                System.out.println("  " + entry.getKey() + " -> partitions " + entry.getValue());
            }
        }
        System.out.println("  idle consumers: " + idle);
    }

    public static void main(String[] args) {
        show(8);
        System.out.println();
        show(3);

        System.out.println();
        System.out.println("Same key -> same partition (partition = hash(key) mod " + PARTITIONS + "):");
        String[] keys = {"user-17", "user-42", "user-17", "user-99", "user-42", "user-17"};
        for (String key : keys) {
            int partition = Math.floorMod(key.hashCode(), PARTITIONS);
            System.out.println("  message for " + key + " -> partition " + partition);
        }
    }
}
