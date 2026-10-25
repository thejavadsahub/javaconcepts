package demos.advice.advised;

//Author @dsa.java.hub
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** A second controller: the same one advice class also covers it. */
@RestController
@RequestMapping("/advised")
public class AdvisedOrderController {

    @GetMapping("/orders/{id}")
    public String order(@PathVariable String id) {
        if (id.equals("boom")) throw new IllegalStateException("connection to internal-db-host:5432 refused");   // an internal detail that must not leak
        int number = Integer.parseInt(id);                                                          // "abc" -> NumberFormatException
        if (number <= 0) throw new IllegalArgumentException("order id must be positive");
        return "order " + number;
    }
}
