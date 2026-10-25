package demos.singleton;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * BUG: Spring beans are singletons by default: ONE instance serves every request of every user.
 * A field that holds one user's data is therefore shared by all users.
 */
@Service
public class CartService {

    private final List<String> items = new ArrayList<>();         // per-user data in a shared object

    public void add(String item) {
        items.add(item);
    }

    public List<String> items() {
        return items;
    }
}
