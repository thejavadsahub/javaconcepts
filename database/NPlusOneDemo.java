package database;

//Author @dsa.java.hub
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The N+1 query problem (what JPA does with a LAZY @OneToMany inside a loop).
 *
 * This is a plain-Java model of what a real SQLite run showed with a statement trace:
 * 5 authors with 2, 1, 3, 1 and 2 books. Loading the authors and then asking for each author's
 * books in a loop sends 1 + 5 = 6 queries. One JOIN query returns the same data in 1 query.
 * In JPA the fix is a "join fetch" (or an entity graph) instead of letting each author load its books lazily.
 */
public class NPlusOneDemo {

    record Author(int id, String name) { }

    record Book(int id, int authorId, String title) { }

    /** A tiny database that remembers every SQL statement it receives. */
    static class Database {
        final List<Author> authors = List.of(
                new Author(1, "Ana"), new Author(2, "Ben"), new Author(3, "Cy"),
                new Author(4, "Dee"), new Author(5, "Eli"));
        final List<Book> books = List.of(
                new Book(1, 1, "a1"), new Book(2, 1, "a2"), new Book(3, 2, "b1"),
                new Book(4, 3, "c1"), new Book(5, 3, "c2"), new Book(6, 3, "c3"),
                new Book(7, 4, "d1"), new Book(8, 5, "e1"), new Book(9, 5, "e2"));
        final List<String> statements = new ArrayList<>();

        List<Author> allAuthors() {
            statements.add("select id, name from author");
            return authors;
        }

        List<Book> booksOf(int authorId) {
            statements.add("select id, title from book where author_id = " + authorId);
            return books.stream().filter(b -> b.authorId() == authorId).toList();
        }

        /** One query: every author joined with their books (an author without books still appears once). */
        Map<String, Integer> bookCountPerAuthorWithJoin() {
            statements.add("select a.id, a.name, b.id from author a left join book b on b.author_id = a.id");
            Map<String, Integer> counts = new LinkedHashMap<>();
            for (Author author : authors) {
                counts.put(author.name(), 0);
                for (Book book : books) {
                    if (book.authorId() == author.id()) counts.merge(author.name(), 1, Integer::sum);
                }
            }
            return counts;
        }
    }

    static void printStatements(Database db) {
        for (int i = 0; i < db.statements.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + db.statements.get(i));
        }
    }

    public static void main(String[] args) {
        Database lazyDb = new Database();
        Map<String, Integer> lazy = new LinkedHashMap<>();
        for (Author author : lazyDb.allAuthors()) {                         // 1 query for the authors...
            lazy.put(author.name(), lazyDb.booksOf(author.id()).size());    // ...plus 1 more per author
        }
        System.out.println("Lazy loading in a loop, SQL sent:");
        printStatements(lazyDb);
        System.out.println("lazy: " + lazy + " queries = " + lazyDb.statements.size());

        Database joinDb = new Database();
        Map<String, Integer> joined = joinDb.bookCountPerAuthorWithJoin();
        System.out.println("Single JOIN, SQL sent:");
        printStatements(joinDb);
        System.out.println("join fetch: " + joined + " queries = " + joinDb.statements.size());
    }
}
