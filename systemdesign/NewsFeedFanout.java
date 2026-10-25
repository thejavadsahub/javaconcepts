package systemdesign;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * News feed: fan-out on write (push) vs fan-out on read (pull).
 *
 * Nakul follows Ana (3 followers), Star (1,000,000 followers) and Ben (3 followers).
 * PUSH copies every post into each follower's timeline when it is written: reading is one lookup,
 * but a post by Star costs 1,000,000 writes. PULL stores a post once and merges the feeds of
 * everyone you follow when you open the app: writing is cheap, reading costs one read per followed account.
 */
public class NewsFeedFanout {

    public static void main(String[] args) {
        Map<String, List<String>> followersOf = new HashMap<>();
        followersOf.put("Ana", List.of("Nakul", "Priya", "Ravi"));
        followersOf.put("Ben", List.of("Nakul", "Priya", "Ravi"));
        List<String> starFans = new ArrayList<>(List.of("Nakul", "Priya", "Ravi"));
        for (int i = 0; i < 999_997; i++) starFans.add("u" + i);
        followersOf.put("Star", starFans);

        List<String> nakulFollows = List.of("Ana", "Ben", "Star");
        String[][] posts = {{"Ana", "a1"}, {"Star", "s1"}, {"Ben", "b1"}};      // author, post id (oldest first)

        // PUSH: write each post into the timeline of every follower
        Map<String, List<String>> timelines = new HashMap<>();
        long pushWrites = 0;
        for (String[] post : posts) {
            for (String follower : followersOf.get(post[0])) {
                timelines.computeIfAbsent(follower, k -> new ArrayList<>()).add(0, post[1]);   // newest first
                pushWrites++;
            }
        }
        List<String> pushFeed = timelines.get("Nakul");
        int pushReads = 1;                                                     // the whole feed is already in one place

        // PULL: write each post once, into the author's own list, and merge when the feed is opened
        Map<String, List<String>> postsByAuthor = new HashMap<>();
        long pullWrites = 0;
        for (String[] post : posts) {
            postsByAuthor.computeIfAbsent(post[0], k -> new ArrayList<>()).add(0, post[1]);
            pullWrites++;
        }
        int pullReads = 0;
        List<String> pullFeed = new ArrayList<>();
        for (String author : nakulFollows) {
            pullReads++;                                                       // one read per followed account
            pullFeed.addAll(postsByAuthor.getOrDefault(author, List.of()));
        }
        List<String> postOrder = List.of("a1", "s1", "b1");
        pullFeed.sort(Comparator.comparingInt(id -> -postOrder.indexOf(id)));  // newest first again

        System.out.printf("PUSH: writes %,d (Star alone %,d), Nakul opens feed: %d read -> %s%n",
                pushWrites, followersOf.get("Star").size(), pushReads, pushFeed);
        System.out.printf("PULL: writes %d, Nakul opens feed: %d reads + merge -> %s%n",
                pullWrites, pullReads, pullFeed);
    }
}
