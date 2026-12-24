package my.utm.jdbc.connection;

import java.sql.Connection;
import javax.sql.DataSource;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Automatic Spring Boot DataSource Verification
// Spring Boot reads application.properties and supplies a pooled HikariCP DataSource bean.
@Component
public class C02_AutoDataSourceCheck implements CommandLineRunner {

    private final DataSource dataSource;

    // Inject the auto-configured DataSource through the constructor.
    public C02_AutoDataSourceCheck(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) throws Exception {
        // Borrow a connection from the pool and return it automatically when the block ends.
        try (Connection conn = dataSource.getConnection()) {
            System.out.println("Spring Boot DataSource connected: " + conn.getCatalog());
        }
    }
}
