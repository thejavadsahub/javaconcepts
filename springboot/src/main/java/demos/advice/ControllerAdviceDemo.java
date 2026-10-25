package demos.advice;

//Author @dsa.java.hub
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

/**
 * @RestControllerAdvice: one class for all error handling. A real embedded web server starts on a free
 * port and the demo calls it with a real HTTP client. /plain/... has no advice, /advised/... is covered
 * by GlobalExceptionHandler. Run it with:  ./gradlew runAdvice
 */
@SpringBootApplication
public class ControllerAdviceDemo {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(ControllerAdviceDemo.class);
        // This project also has Spring Security and a database on its classpath for the other demos.
        // They are switched off here so that this demo is only about error handling.
        String unusedAutoConfigurations = String.join(",",
                "org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration",
                "org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration",
                "org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration",
                "org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterAutoConfiguration",
                "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration");
        app.setDefaultProperties(Map.of(
                "server.port", "0",
                "spring.main.banner-mode", "off",
                "spring.autoconfigure.exclude", unusedAutoConfigurations,
                "logging.level.root", "WARN",
                "logging.level.org.apache.catalina.core", "OFF"));            // hides the server-side stack trace of the unhandled error
        try (ConfigurableApplicationContext context = app.run(args)) {
            // the demo itself runs in the CommandLineRunner below
        }
    }

    static void get(HttpClient client, String baseUrl, String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path)).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        String body = response.body().replaceAll("\"timestamp\":\"[^\"]*\",?", "");     // the time changes on every run
        System.out.printf("  GET %-22s -> %d %s%n", path, response.statusCode(), body);
    }

    @Bean
    CommandLineRunner demo(Environment environment) {
        return args -> {
            String baseUrl = "http://localhost:" + environment.getProperty("local.server.port");
            HttpClient client = HttpClient.newHttpClient();

            System.out.println("BEFORE: no advice. The exception escapes and Spring Boot answers with its default 500:");
            get(client, baseUrl, "/plain/users/99");

            System.out.println("AFTER: one @RestControllerAdvice for both controllers, the same error shape everywhere:");
            get(client, baseUrl, "/advised/users/99");
            get(client, baseUrl, "/advised/orders/abc");
            get(client, baseUrl, "/advised/orders/boom");
            get(client, baseUrl, "/advised/orders/7");
        };
    }
}
