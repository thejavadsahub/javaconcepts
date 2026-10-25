package demos.advice.advised;

//Author @dsa.java.hub
import demos.advice.NotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** AFTER: the controller just throws. It has no try/catch and no error formatting. */
@RestController
@RequestMapping("/advised")
public class AdvisedUserController {

    @GetMapping("/users/{id}")
    public String user(@PathVariable int id) {
        if (id == 99) throw new NotFoundException("user 99 not found");
        return "user " + id;
    }
}
