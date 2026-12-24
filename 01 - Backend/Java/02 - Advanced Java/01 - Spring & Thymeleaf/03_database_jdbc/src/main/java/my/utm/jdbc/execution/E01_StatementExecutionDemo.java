package my.utm.jdbc.execution;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// Basic SQL Execution With Statement
// Use Statement only for fixed SQL strings without untrusted user input.
public class E01_StatementExecutionDemo {

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/cbs_db";
        String user = "cbs_user";
        String password = System.getenv("CBS_DB_PASSWORD");

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {

            // 1. executeQuery(): Used for SELECT statements that return a ResultSet.
            String selectSql = "SELECT id, service, location FROM slots";
            try (ResultSet rs = stmt.executeQuery(selectSql)) {
                while (rs.next()) {
                    System.out.println(
                        rs.getLong("id") + " " +
                        rs.getString("service") + " " +
                        rs.getString("location")
                    );
                }
            }

            // 2. executeUpdate(): Used for INSERT, UPDATE, and DELETE statements.
            // It returns the number of rows affected by the SQL statement.
            String updateSql = "UPDATE slots SET location = 'Lab B' WHERE id = 101";
            int affectedRows = stmt.executeUpdate(updateSql);
            System.out.println("Rows updated: " + affectedRows);

            // 3. execute(): General execution method that returns true if the first result is a ResultSet.
            boolean hasResultSet = stmt.execute("SELECT COUNT(*) FROM slots");
            System.out.println("Returned a ResultSet: " + hasResultSet);

        } catch (SQLException e) {
            System.out.println("Database operation failed: " + e.getMessage());
        }
    }
}
