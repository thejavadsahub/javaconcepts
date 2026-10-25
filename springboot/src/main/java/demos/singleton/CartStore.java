package demos.singleton;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/** Stands in for a database or a Redis cache: data belongs to a user id, not to the bean. */
@Repository
public class CartStore {

    private final Map<String, List<String>> cartsByUser = new ConcurrentHashMap<>();

    public void add(String userId, String item) {
        cartsByUser.computeIfAbsent(userId, id -> new ArrayList<>()).add(item);
    }

    public List<String> items(String userId) {
        return List.copyOf(cartsByUser.getOrDefault(userId, List.of()));
    }
}
