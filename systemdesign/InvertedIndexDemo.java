package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/**
 * Inverted index: searching "redmi" without scanning product rows.
 *
 * A normal table maps product -> words. An inverted index flips it: word -> the products that contain
 * it (a "postings list"). A search jumps straight to the list for the word instead of reading every
 * product title. Search engines like Elasticsearch and Lucene are built on this idea.
 * 50,000 generated products (seeded Random, so every run is the same).
 */
public class InvertedIndexDemo {

    static List<String> words(String title) {
        return List.of(title.toLowerCase().split(" "));
    }

    static Map<String, List<Integer>> buildIndex(List<String> titles) {
        Map<String, List<Integer>> index = new TreeMap<>();
        for (int id = 0; id < titles.size(); id++) {
            for (String word : words(titles.get(id))) {
                List<Integer> postings = index.computeIfAbsent(word, k -> new ArrayList<>());
                if (postings.isEmpty() || postings.get(postings.size() - 1) != id) postings.add(id);
            }
        }
        return index;
    }

    static List<Integer> intersect(List<Integer> a, List<Integer> b) {
        List<Integer> both = new ArrayList<>();
        int i = 0;
        int j = 0;
        while (i < a.size() && j < b.size()) {                    // both lists are sorted, so walk them together
            if (a.get(i).equals(b.get(j))) { both.add(a.get(i)); i++; j++; }
            else if (a.get(i) < b.get(j)) i++;
            else j++;
        }
        return both;
    }

    public static void main(String[] args) {
        List<String> tiny = List.of("Redmi Note 5G", "Apple iPhone", "Redmi Buds", "Samsung Galaxy 5G");
        System.out.println("A tiny example, 4 products:");
        for (int id = 0; id < tiny.size(); id++) System.out.println("  product " + id + ": " + tiny.get(id));
        System.out.println("  inverted index (word -> product ids):");
        buildIndex(tiny).forEach((word, ids) -> System.out.println("    " + word + " -> " + ids));

        String[] brands = {"Redmi", "Samsung", "Apple", "OnePlus", "Realme", "Vivo", "Oppo", "Nokia"};
        String[] types = {"Phone", "Case", "Charger", "Earbuds", "Cover", "Cable"};
        String[] extras = {"5G", "Pro", "Max", "Lite", "128GB", "256GB", "Black", "Blue"};
        Random random = new Random(1);
        List<String> titles = new ArrayList<>();
        for (int i = 0; i < 50_000; i++) {
            titles.add(brands[random.nextInt(brands.length)] + " " + types[random.nextInt(types.length)] + " "
                    + extras[random.nextInt(extras.length)]);
        }
        Map<String, List<Integer>> index = buildIndex(titles);

        System.out.println();
        System.out.printf("%,d products. Search \"redmi\":%n", titles.size());
        int scanned = 0;
        List<Integer> byScan = new ArrayList<>();
        for (int id = 0; id < titles.size(); id++) {
            scanned++;                                              // read every row and look inside the title
            if (words(titles.get(id)).contains("redmi")) byScan.add(id);
        }
        List<Integer> byIndex = index.get("redmi");
        System.out.printf("  without an index: read %,d rows -> %,d matches%n", scanned, byScan.size());
        System.out.printf("  with the index:   read 1 postings list -> %,d matches (the same: %s)%n",
                byIndex.size(), byIndex.equals(byScan));
        System.out.println("  first matches: " + byIndex.subList(0, 3).stream().map(titles::get).toList());

        List<Integer> both = intersect(index.get("redmi"), index.get("5g"));
        System.out.printf("Search \"redmi 5g\" (both words): intersect %,d and %,d ids -> %,d matches%n",
                index.get("redmi").size(), index.get("5g").size(), both.size());
    }
}
