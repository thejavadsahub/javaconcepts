package demos.transactional;

//Author @dsa.java.hub
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class OrderRow {

    @Id
    @GeneratedValue
    private Long id;

    private String item;

    protected OrderRow() {
    }

    public OrderRow(String item) {
        this.item = item;
    }

    public String getItem() {
        return item;
    }
}
