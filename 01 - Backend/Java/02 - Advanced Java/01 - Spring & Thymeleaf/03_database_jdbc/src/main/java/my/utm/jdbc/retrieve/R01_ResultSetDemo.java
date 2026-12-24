package my.utm.jdbc.retrieve;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import my.utm.jdbc.model.Slot;

// Retrieving Rows From ResultSet and Mapping to Java Objects
public class R01_ResultSetDemo {

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/cbs_db";
        String user = "cbs_user";
        String password = System.getenv("CBS_DB_PASSWORD");

        List<Slot> slots = new ArrayList<>();
        String sql = "SELECT id, service, location, starts_at FROM slots ORDER BY starts_at ASC";

        // Close ResultSet, Statement, and Connection in reverse order automatically.
        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // next() moves the cursor forward and returns false when no rows remain.
            while (rs.next()) {
                // Convert each database row into an independent Java Slot object.
                Slot slot = new Slot(
                    rs.getLong("id"),
                    rs.getString("service"),
                    rs.getString("location"),
                    rs.getTimestamp("starts_at").toLocalDateTime()
                );
                slots.add(slot);
            }

            // Print the mapped objects after reading the ResultSet.
            for (Slot slot : slots) {
                System.out.println(slot);
            }

        } catch (SQLException e) {
            System.out.println("Database operation failed: " + e.getMessage());
        }
    }
}
