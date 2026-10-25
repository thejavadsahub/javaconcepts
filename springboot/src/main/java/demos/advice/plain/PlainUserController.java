package demos.advice.plain;

//Author @dsa.java.hub
import demos.advice.NotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** BEFORE: no exception handling at all. Any exception turns into Spring Boot's default 500 error. */
@RestController
@RequestMapping("/plain")
public class PlainUserController {

    @GetMapping("/users/{id}")
    public String user(@PathVariable int id) {
        if (id == 99) throw new NotFoundException("user 99 not found");
        return "user " + id;
    }
}
