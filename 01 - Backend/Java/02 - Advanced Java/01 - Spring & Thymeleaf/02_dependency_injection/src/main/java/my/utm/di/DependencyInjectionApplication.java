package my.utm.di;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/* ============================================================ */
/* Spring Boot Application Entry Point                          */
/* ============================================================ */

// @SpringBootApplication enables auto-configuration and component scanning across my.utm.di and its subpackages.
@SpringBootApplication
public class DependencyInjectionApplication {

    // Bootstrap the Spring ApplicationContext (IoC Container) and start the embedded Tomcat server.
    public static void main(String[] args) {
        SpringApplication.run(DependencyInjectionApplication.class, args);
    }
}
