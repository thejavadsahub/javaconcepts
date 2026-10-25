package demos.security;

//Author @dsa.java.hub
import jakarta.servlet.Filter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.security.web.FilterChainProxy;

/**
 * The Spring Security filter chain: the real list of filters, in the real order, that every request passes
 * through before it reaches a controller. The list is read from the running application, then four requests
 * show where each one is stopped or let through. Run it with:  ./gradlew runSecuritychain
 */
@SpringBootApplication
public class SecurityFilterChainDemo {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(SecurityFilterChainDemo.class);
        app.setDefaultProperties(Map.of(
                "server.port", "0",
                "spring.main.banner-mode", "off",
                "spring.autoconfigure.exclude", "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration",
                "logging.level.root", "WARN"));
        try (ConfigurableApplicationContext context = app.run(args)) {
            // the demo itself runs in the CommandLineRunner below
        }
    }

    static void get(HttpClient client, String baseUrl, String path, String user, String password, String story) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(baseUrl + path));
        String who = "no credentials";
        if (user != null) {
            String token = Base64.getEncoder().encodeToString((user + ":" + password).getBytes(StandardCharsets.UTF_8));
            request.header("Authorization", "Basic " + token);
            who = "as " + user;
        }
        System.out.println("GET " + path + " (" + who + ")");
        HttpResponse<String> response = client.send(request.build(), HttpResponse.BodyHandlers.ofString());
        String challenge = response.headers().firstValue("WWW-Authenticate").map(h -> "  WWW-Authenticate: " + h).orElse("");
        String body = response.body().replaceAll("\"timestamp\":\"[^\"]*\",?", "");     // the time changes on every run
        System.out.println("   -> " + response.statusCode() + " " + body + challenge);
        System.out.println("   " + story);
    }

    @Bean
    CommandLineRunner demo(FilterChainProxy filterChainProxy, Environment environment) {
        return args -> {
            List<Filter> filters = filterChainProxy.getFilterChains().get(0).getFilters();
            System.out.println("A request passes these " + filters.size() + " filters, in this order:");
            for (int i = 0; i < filters.size(); i++) {
                String name = filters.get(i).getClass().getSimpleName();
                System.out.printf("  %2d. %s%s%n", i + 1, name, name.equals("AuditFilter") ? "   <- our own filter" : "");
            }
            System.out.println();

            String baseUrl = "http://localhost:" + environment.getProperty("local.server.port");
            HttpClient client = HttpClient.newHttpClient();
            get(client, baseUrl, "/public", null, null,
                    "AuthorizationFilter: /public is permitAll, so the request goes through to the controller");
            get(client, baseUrl, "/private", null, null,
                    "AuthorizationFilter denies an anonymous caller -> ExceptionTranslationFilter asks the browser to log in (401)");
            get(client, baseUrl, "/private", "ben", "ben-demo-password",
                    "BasicAuthenticationFilter reads the Authorization header and signs ben in, so AuthorizationFilter lets him through");
            get(client, baseUrl, "/admin", "ben", "ben-demo-password",
                    "ben is signed in but only has ROLE_USER -> AuthorizationFilter denies -> ExceptionTranslationFilter answers 403");
            get(client, baseUrl, "/admin", "root", "root-demo-password",
                    "root has ROLE_ADMIN, so the request reaches the controller");
            System.out.println();
            System.out.println("Why does AuditFilter also see GET /error? When a request is denied, the server forwards it internally to /error,");
            System.out.println("and that internal request goes through the same filter chain again.");
        };
    }
}
