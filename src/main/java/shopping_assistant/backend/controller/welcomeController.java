package shopping_assistant.backend.controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class welcomeController {

    @GetMapping("/")
    public String welcome() {
        return "Welcome to the Shopping Assistant Backend API!";
    }
}
