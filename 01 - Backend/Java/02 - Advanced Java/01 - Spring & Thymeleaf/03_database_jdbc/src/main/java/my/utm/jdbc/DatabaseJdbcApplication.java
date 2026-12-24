package my.utm.jdbc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Spring Boot Application Entry Point
// Start the IoC container and auto-configure DataSource using application.properties.
@SpringBootApplication
public class DatabaseJdbcApplication {

    public static void main(String[] args) {
        SpringApplication.run(DatabaseJdbcApplication.class, args);
    }
}
