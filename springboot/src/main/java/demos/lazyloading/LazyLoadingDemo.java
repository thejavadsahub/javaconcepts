package demos.lazyloading;

//Author @dsa.java.hub
import java.util.List;
import java.util.Map;
import org.hibernate.LazyInitializationException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;

/**
 * LazyInitializationException and two fixes. Run it with:  ./gradlew runLazyloading
 * (In a web app Spring Boot's "open session in view" setting keeps the session open for the whole request,
 * which hides this error in controllers. It is better to fix it properly than to rely on that.)
 */
@SpringBootApplication
public class LazyLoadingDemo {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(LazyLoadingDemo.class);
        app.setDefaultProperties(Map.of(
                "spring.main.web-application-type", "none",
                "spring.main.banner-mode", "off",
                "logging.level.root", "WARN"));
        try (ConfigurableApplicationContext context = app.run(args)) {
            // the demo itself runs in the CommandLineRunner below
        }
    }

    static String books(int count) {
        return count + (count == 1 ? " book" : " books");
    }

    @Bean
    CommandLineRunner demo(AuthorRepository repository, AuthorService service) {
        return args -> {
            String[][] data = {{"Ana", "a1", "a2"}, {"Ben", "b1"}, {"Cy", "c1", "c2", "c3"}};
            for (String[] row : data) {
                Author author = new Author(row[0]);
                for (int i = 1; i < row.length; i++) author.addBook(row[i]);
                repository.save(author);
            }

            System.out.println("BUG: use the lazy collection after the transaction has ended");
            List<Author> authors = service.findAll();                 // the transaction ends when this returns
            try {
                System.out.println("  " + authors.get(0).getName() + " has " + books(authors.get(0).getBooks().size()));
            } catch (LazyInitializationException e) {
                System.out.println("  " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }

            System.out.println("FIX 1: join fetch, the books come with the authors in one query");
            for (Author author : service.findAllWithBooks()) {
                System.out.println("  " + author.getName() + " has " + books(author.getBooks().size()));
            }

            System.out.println("FIX 2: read the books inside the transaction and return a DTO");
            for (AuthorSummary summary : service.summaries()) {
                System.out.println("  " + summary.name() + " has " + books(summary.bookCount()));
            }
        };
    }
}
