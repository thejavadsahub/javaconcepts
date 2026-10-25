package demos.singleton;

//Author @dsa.java.hub
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * THE FIX: the bean is stateless. It has no field with a user's data, so it is safe to share.
 * Everything that belongs to one user is passed in as a parameter and kept in a store keyed by the user id.
 * (Another fix is a prototype or request scoped bean, but a stateless singleton is the simplest and the fastest.)
 */
@Service
public class SafeCartService {

    private final CartStore store;

    public SafeCartService(CartStore store) {
        this.store = store;
    }

    public void add(String userId, String item) {
        store.add(userId, item);
    }

    public List<String> items(String userId) {
        return store.items(userId);
    }
}
