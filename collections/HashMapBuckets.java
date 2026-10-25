package collections;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * How HashMap picks a bucket for a key.
 *
 * HashMap starts with 16 buckets and doubles that when more than 75% are used. The bucket of a key is
 *     index = (capacity - 1) & (h ^ (h >>> 16))     where h = key.hashCode()
 * Keys that land in the same bucket are chained one after another (a collision).
 *
 * This is the exact formula used inside java.util.HashMap, so the indices printed here are the ones a
 * real HashMap with these keys uses. No reflection is needed, so it runs with a plain "java" command.
 */
public class HashMapBuckets {

    static int bucketIndex(String key, int capacity) {
        int h = key.hashCode();
        return (capacity - 1) & (h ^ (h >>> 16));
    }

    public static void main(String[] args) {
        String[] keys = args.length > 0
                ? args
                : new String[]{"Ann", "Bob", "Cat", "Dan", "Eve", "Fay", "Gus", "Hal", "Ivy", "Jon"};

        Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i < keys.length; i++) map.put(keys[i], i + 1);

        int capacity = 16;
        while (keys.length > capacity * 0.75) capacity *= 2;       // a resize happens once size > 75% of capacity
        System.out.println("capacity " + capacity);

        List<List<String>> buckets = new ArrayList<>();
        for (int i = 0; i < capacity; i++) buckets.add(new ArrayList<>());
        for (String key : keys) buckets.get(bucketIndex(key, capacity)).add(key);      // chain in insertion order

        for (int i = 0; i < capacity; i++) {
            if (!buckets.get(i).isEmpty()) System.out.println(i + ": " + String.join(" ", buckets.get(i)));
        }
        for (String key : keys) {
            System.out.println(key + " hash=" + key.hashCode() + " idx=" + bucketIndex(key, capacity));
        }
        System.out.println("get(Eve)=" + map.get("Eve") + " size=" + map.size());
    }
}
