package demos.transactional;

//Author @dsa.java.hub
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;

/**
 * @Transactional self-invocation: the annotation silently does nothing when a method calls another
 * method of the same class. Each scenario saves a row and then throws; a working transaction rolls the row back.
 * Run it with:  ./gradlew runTransactional
 */
@SpringBootApplication
public class TransactionalSelfInvocationDemo {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(TransactionalSelfInvocationDemo.class);
        app.setDefaultProperties(Map.of(
                "spring.main.web-application-type", "none",
                "spring.main.banner-mode", "off",
                "logging.level.root", "WARN"));
        try (ConfigurableApplicationContext context = app.run(args)) {
            // the demo itself runs in the CommandLineRunner below
        }
    }

    @Bean
    CommandLineRunner demo(OrderService service, OrderRowRepository repository) {
        return args -> {
            System.out.println("1) Calling the @Transactional method from OUTSIDE (through the Spring proxy)");
            try {
                service.saveThenFail("phone");
            } catch (IllegalStateException e) {
                System.out.println("   exception: " + e.getMessage());
            }
            System.out.println("   'phone' rows saved: " + repository.countByItem("phone") + "  -> rolled back, as expected");

            System.out.println("2) BUG: placeOrder() calls saveThenFail() on the same class (self-invocation)");
            try {
                service.placeOrder("laptop");
            } catch (IllegalStateException e) {
                System.out.println("   exception: " + e.getMessage());
            }
            System.out.println("   'laptop' rows saved: " + repository.countByItem("laptop") + "  -> NOT rolled back, @Transactional did nothing");

            System.out.println("3) FIX: the @Transactional method is on another bean (OrderWriter)");
            try {
                service.placeOrderFixed("tablet");
            } catch (IllegalStateException e) {
                System.out.println("   exception: " + e.getMessage());
            }
            System.out.println("   'tablet' rows saved: " + repository.countByItem("tablet") + "  -> rolled back");
        };
    }
}
