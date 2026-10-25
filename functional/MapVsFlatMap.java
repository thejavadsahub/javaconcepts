package functional;

//Author @dsa.java.hub
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * map vs flatMap in streams.
 * map turns each element into exactly ONE new element, so if your function returns a list you end up
 * with a stream of lists. flatMap turns each element into a stream and then flattens all of those
 * streams into one, so you get a single stream of the inner elements.
 */
public class MapVsFlatMap {

    record Order(String id, List<String> items) { }

    public static void main(String[] args) {
        List<Order> orders = List.of(
                new Order("o1", List.of("pen", "book")),
                new Order("o2", List.of("bag")),
                new Order("o3", List.of("pen", "lamp", "cup")));

        List<List<String>> mapped = orders.stream().map(Order::items).collect(Collectors.toList());
        System.out.println("map     : " + mapped + "  -> " + mapped.size() + " elements, each one is a list");

        List<String> flatMapped = orders.stream().flatMap(order -> order.items().stream()).collect(Collectors.toList());
        System.out.println("flatMap : " + flatMapped + "  -> " + flatMapped.size() + " elements, one flat list");

        List<String> distinctItems = orders.stream().flatMap(order -> order.items().stream()).distinct().sorted().toList();
        System.out.println("flatMap + distinct + sorted: " + distinctItems);

        List<String> lines = List.of("to be", "or not to be");
        System.out.println("map     of split lines: " + lines.stream().map(line -> Arrays.toString(line.split(" "))).toList()
                + "  (arrays, still nested)");
        System.out.println("flatMap of split lines: " + lines.stream().flatMap(line -> Arrays.stream(line.split(" "))).toList()
                + "  (words)");
    }
}
