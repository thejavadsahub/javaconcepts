package demos.singleton;

//Author @dsa.java.hub
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;

/**
 * A singleton bean that keeps per-user state: user A's data shows up in user B's response.
 * Two "requests" from two users call the same bean. Run it with:  ./gradlew runSingleton
 */
@SpringBootApplication
public class SingletonStateDemo {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(SingletonStateDemo.class);
        app.setDefaultProperties(Map.of(
                "spring.main.web-application-type", "none",
                "spring.main.banner-mode", "off",
                "logging.level.root", "WARN"));
        try (ConfigurableApplicationContext context = app.run(args)) {
            // the demo itself runs in the CommandLineRunner below
        }
    }

    @Bean
    CommandLineRunner demo(ApplicationContext context, CartService cart, SafeCartService safeCart) {
        return args -> {
            System.out.println("BUG: a singleton bean with a field that holds one user's data");
            System.out.println("  same CartService instance every time: "
                    + (context.getBean(CartService.class) == context.getBean(CartService.class)));
            cart.add("phone");
            System.out.println("  request from Asha: add phone  -> Asha's cart: " + cart.items());
            cart.add("book");
            System.out.println("  request from Ben:  add book   -> Ben's cart:  " + cart.items() + "   <- Ben sees Asha's phone");
            System.out.println("  request from Asha: show cart  -> Asha's cart: " + cart.items() + "   <- Asha now has Ben's book");

            System.out.println("FIX: the bean keeps no user data, the data is stored per user id");
            safeCart.add("asha", "phone");
            System.out.println("  request from Asha: add phone  -> Asha's cart: " + safeCart.items("asha"));
            safeCart.add("ben", "book");
            System.out.println("  request from Ben:  add book   -> Ben's cart:  " + safeCart.items("ben"));
            System.out.println("  request from Asha: show cart  -> Asha's cart: " + safeCart.items("asha"));
        };
    }
}
