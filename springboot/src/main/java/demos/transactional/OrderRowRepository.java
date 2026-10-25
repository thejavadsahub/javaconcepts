package demos.transactional;

//Author @dsa.java.hub
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRowRepository extends JpaRepository<OrderRow, Long> {

    long countByItem(String item);
}
