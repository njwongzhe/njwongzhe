package my.utm.jpa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Spring Boot Application Entry Point
// Start the IoC container and auto-configure DataSource, EntityManagerFactory, and TransactionManager.
@SpringBootApplication
public class DatabaseJpaApplication {

    public static void main(String[] args) {
        SpringApplication.run(DatabaseJpaApplication.class, args);
    }
}
