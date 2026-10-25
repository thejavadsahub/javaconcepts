package demos.lazyloading;

//Author @dsa.java.hub
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The database session (the Hibernate Session) lives exactly as long as the @Transactional method.
 * Anything returned from a method is "detached" once the method ends, and its lazy collections can no longer be loaded.
 */
@Service
public class AuthorService {

    private final AuthorRepository repository;

    public AuthorService(AuthorRepository repository) {
        this.repository = repository;
    }

    /** The books are NOT loaded here; they are lazy proxies that need a session later. */
    @Transactional(readOnly = true)
    public List<Author> findAll() {
        return repository.findAll();
    }

    /** FIX 1: load the books in the same query with a join fetch. */
    @Transactional(readOnly = true)
    public List<Author> findAllWithBooks() {
        return repository.findAllWithBooks();
    }

    /** FIX 2: read the books INSIDE the transaction and return a plain DTO. */
    @Transactional(readOnly = true)
    public List<AuthorSummary> summaries() {
        return repository.findAll().stream()
                .map(author -> new AuthorSummary(author.getName(), author.getBooks().size()))
                .toList();
    }
}
