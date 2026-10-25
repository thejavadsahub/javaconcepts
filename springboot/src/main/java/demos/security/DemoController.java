package demos.security;

//Author @dsa.java.hub
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {

    @GetMapping("/public")
    public String publicPage() {
        return "public page";
    }

    @GetMapping("/private")
    public String privatePage(Principal principal) {
        return "private page for " + principal.getName();
    }

    @GetMapping("/admin")
    public String adminPage() {
        return "admin page";
    }
}
