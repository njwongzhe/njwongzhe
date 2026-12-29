package my.utm.security.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// Authentication View Controller
// Serves GET /login while Spring Security handles POST /login and POST /logout automatically.
// Do not add a POST /login handler or reintroduce the old POST /demo-login endpoint.
@Controller
public class AuthController {

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }
}
