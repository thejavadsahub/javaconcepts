package web;

//Author @dsa.java.hub
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * REST API design and status codes, with a real HTTP server and client from the JDK.
 * One server answers six requests and each one returns the status code that fits the situation:
 *   200 OK, 201 Created (+ Location header), 404 Not Found, 400 Bad Request,
 *   204 No Content (nothing to send back), 401 Unauthorized (no Authorization header).
 */
public class RestApiDemo {

    static final Map<Integer, String> users = new ConcurrentHashMap<>(Map.of(7, "Ana"));
    static int nextId = 8;

    static void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String requestBody = new String(exchange.getRequestBody().readAllBytes());
        Headers responseHeaders = exchange.getResponseHeaders();

        int status;
        String responseBody = "";
        if (exchange.getRequestHeaders().getFirst("Authorization") == null) {
            status = 401;                                              // we do not know who is asking
        } else if (method.equals("POST") && path.equals("/users")) {
            if (!requestBody.contains("\"name\"")) {
                status = 400;                                          // the client sent a bad request
            } else {
                int id = nextId++;
                users.put(id, "Ben");
                responseHeaders.add("Location", "/users/" + id);       // where the new resource lives
                status = 201;
                responseBody = "{\"id\":" + id + "}";
            }
        } else {
            int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
            if (!users.containsKey(id)) {
                status = 404;                                          // that user does not exist
            } else if (method.equals("GET")) {
                status = 200;
                responseBody = "{\"id\":" + id + ",\"name\":\"" + users.get(id) + "\"}";
            } else if (method.equals("DELETE")) {
                users.remove(id);
                status = 204;                                          // done, nothing to send back
            } else {
                status = 405;                                          // method not allowed
            }
        }

        byte[] bytes = responseBody.getBytes();
        exchange.sendResponseHeaders(status, status == 204 ? -1 : bytes.length);
        if (status != 204) exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);    // port 0 = any free port
        server.createContext("/users", RestApiDemo::handle);
        server.start();
        int port = server.getAddress().getPort();
        HttpClient client = HttpClient.newHttpClient();

        // method, path, body, "noauth" to leave out the Authorization header
        String[][] requests = {
                {"GET", "/users/7", "", ""},
                {"POST", "/users", "{\"name\":\"Ben\"}", ""},
                {"GET", "/users/99", "", ""},
                {"POST", "/users", "{}", ""},
                {"DELETE", "/users/7", "", ""},
                {"GET", "/users/8", "", "noauth"}};

        for (String[] r : requests) {
            HttpRequest.BodyPublisher body = r[2].isEmpty()
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(r[2]);
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + r[1]))
                    .method(r[0], body);
            if (!r[3].equals("noauth")) builder.header("Authorization", "Bearer t");

            HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            String location = response.headers().firstValue("Location").map(l -> "Location: " + l).orElse("");
            System.out.printf("%-6s %-10s -> %d %s %s%n", r[0], r[1], response.statusCode(), location, response.body());
        }
        server.stop(0);
    }
}
