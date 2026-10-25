package demos.lazyloading;

//Author @dsa.java.hub
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    /** Loads each author together with their books in ONE query (a "join fetch"). */
    @Query("select a from Author a join fetch a.books")
    List<Author> findAllWithBooks();
}
