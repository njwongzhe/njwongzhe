package my.utm.jdbc.execution;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

// Safe SQL Execution With PreparedStatement
// Parameter binding separates SQL instructions from user data to prevent SQL injection.
public class E02_PreparedStatementDemo {

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/cbs_db";
        String user = "cbs_user";
        String password = System.getenv("CBS_DB_PASSWORD");

        // Unsafe Approach (Do Not Use With User Input)
        // String unsafeSql = "SELECT * FROM slots WHERE location = '" + userInput + "'";
        // An attacker input such as "' OR '1'='1" alters the SQL command meaning.

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            selectByLocation(conn, "Lab A");
            insertSlot(conn, "Algorithms Clinic", "Lab C", LocalDateTime.now().plusDays(2));
        } catch (SQLException e) {
            System.out.println("Database operation failed: " + e.getMessage());
        }
    }

    // Parameterized SELECT Example
    private static void selectByLocation(Connection conn, String location) throws SQLException {
        // Use ? placeholders for dynamic data values.
        String sql = "SELECT id, service, location FROM slots WHERE location = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            // JDBC parameter indexes start at 1 (not 0).
            stmt.setString(1, location);

            // Call executeQuery() without passing the SQL string again.
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    System.out.println(rs.getLong("id") + " " + rs.getString("service"));
                }
            }
        }
    }

    // Parameterized INSERT Example
    private static void insertSlot(Connection conn, String service, String location, LocalDateTime startsAt)
            throws SQLException {
        String sql = "INSERT INTO slots (service, location, starts_at) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            // Bind each placeholder according to its position and data type.
            stmt.setString(1, service);
            stmt.setString(2, location);
            stmt.setTimestamp(3, Timestamp.valueOf(startsAt));

            // Call executeUpdate() to get the affected row count.
            int rows = stmt.executeUpdate();
            System.out.println("Rows inserted: " + rows);
        }
    }
}
