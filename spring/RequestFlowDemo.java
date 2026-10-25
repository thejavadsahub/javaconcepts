package spring;

//Author @dsa.java.hub
import java.util.Map;
import java.util.Optional;

/**
 * How a Spring Boot request flows: Controller -> Service -> Repository -> database, and back.
 *
 * This file models what Spring does. It uses no Spring classes: the class names and the order of
 * the steps are the ones you meet in a real Spring Boot app (DispatcherServlet, @RestController,
 * @Service, a Spring Data repository, an exception handler), written as plain Java so you can run it.
 */
public class RequestFlowDemo {

    record User(int id, String name) { }

    static class NotFoundException extends RuntimeException {
        NotFoundException(String message) {
            super(message);
        }
    }

    record Response(int status, String reason, String body) { }

    static void trace(int depth, String who, String message) {
        System.out.printf("%s%-18s %s%n", "  ".repeat(depth), who, message);
    }

    /** The data layer: in a real app this is a Spring Data repository talking to the database. */
    static class UserRepository {
        private final Map<Integer, User> table = Map.of(7, new User(7, "Ana"), 8, new User(8, "Ben"));

        Optional<User> findById(int id) {
            trace(3, "UserRepository", "runs: SELECT * FROM users WHERE id = " + id);
            Optional<User> row = Optional.ofNullable(table.get(id));
            trace(3, "UserRepository", row.isPresent() ? "<- row found: " + row.get() : "<- no row found");
            return row;
        }
    }

    /** The business layer: rules live here. */
    static class UserService {
        private final UserRepository repository = new UserRepository();

        User getUser(int id) {
            trace(2, "UserService", "calls userRepository.findById(" + id + ")");
            User user = repository.findById(id).orElseThrow(() -> {
                trace(2, "UserService", "no user -> throws NotFoundException");
                return new NotFoundException("User " + id + " not found");
            });
            trace(2, "UserService", "<- " + user);
            return user;
        }
    }

    /** The web layer: maps a URL to a method and turns the result into JSON. */
    static class UserController {
        private final UserService service = new UserService();

        String getUser(int id) {
            trace(1, "UserController", "calls userService.getUser(" + id + ")");
            User user = service.getUser(id);
            String json = "{\"id\":" + user.id() + ",\"name\":\"" + user.name() + "\"}";
            trace(1, "UserController", "<- " + user + " (Jackson turns it into JSON)");
            return json;
        }
    }

    /** The front door: every request enters here first. */
    static class DispatcherServlet {
        private final UserController controller = new UserController();

        Response handle(String method, String path) {
            int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
            trace(0, "DispatcherServlet", "receives " + method + " " + path + ", finds the handler UserController.getUser(" + id + ")");
            try {
                String json = controller.getUser(id);
                return new Response(200, "OK", json);
            } catch (NotFoundException e) {
                trace(0, "DispatcherServlet", "catches NotFoundException -> the exception handler maps it to 404");
                return new Response(404, "Not Found", "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    public static void main(String[] args) {
        DispatcherServlet servlet = new DispatcherServlet();
        for (String path : new String[]{"/users/7", "/users/99"}) {
            System.out.println("=== GET " + path + " ===");
            Response response = servlet.handle("GET", path);
            trace(0, "DispatcherServlet", "sends: " + response.status() + " " + response.reason() + " " + response.body());
            System.out.println();
        }
    }
}
