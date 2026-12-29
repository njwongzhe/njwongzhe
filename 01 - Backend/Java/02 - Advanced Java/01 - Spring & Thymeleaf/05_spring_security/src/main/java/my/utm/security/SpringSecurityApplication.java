package my.utm.security;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Spring Boot Application Entry Point
// Start the IoC container and auto-configure Spring Security, Web MVC, Thymeleaf, and Spring Data JPA.
@SpringBootApplication
public class SpringSecurityApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringSecurityApplication.class, args);
    }
}
