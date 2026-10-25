package demos.lazyloading;

//Author @dsa.java.hub
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Author {

    @Id
    @GeneratedValue
    private Long id;

    private String name;

    // A @OneToMany collection is LAZY by default: the books are only loaded from the database the
    // first time someone touches the collection, and that needs a database session that is still open.
    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL)
    private List<Book> books = new ArrayList<>();

    protected Author() {
    }

    public Author(String name) {
        this.name = name;
    }

    public void addBook(String title) {
        books.add(new Book(title, this));
    }

    public String getName() {
        return name;
    }

    public List<Book> getBooks() {
        return books;
    }
}
