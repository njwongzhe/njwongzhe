package my.utm.jdbc.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Manual JDBC Connection Example Using DriverManager
// Close the physical connection automatically with try-with-resources.
public class C01_ManualConnectionDemo {

    public static void main(String[] args) {
        // JDBC URL format: jdbc:<dbms>://<host>:<port>/<database>.
        String url = "jdbc:mysql://localhost:3306/cbs_db";
        String user = "cbs_user";
        // Read the password from an environment variable instead of source code.
        String password = System.getenv("CBS_DB_PASSWORD");

        // DriverManager locates the MySQL driver and opens a new physical connection.
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("Database connected: " + conn.getCatalog());
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }
}
