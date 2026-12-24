package my.utm.jdbc.retrieve;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import my.utm.jdbc.model.Slot;
import org.springframework.stereotype.Repository;

// Complete JDBC Repository Combining DataSource, PreparedStatement, and ResultSet Mapping
@Repository
public class JdbcSlotRepository implements SlotRepository {

    private final DataSource dataSource;

    // Receive the Spring Boot auto-configured HikariCP DataSource via constructor injection.
    public JdbcSlotRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Slot> findAll() {
        List<Slot> slots = new ArrayList<>();
        String sql = "SELECT id, service, location, starts_at FROM slots ORDER BY starts_at ASC";

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                slots.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to retrieve slots.", e);
        }

        return slots;
    }

    @Override
    public List<Slot> findByLocation(String location) {
        List<Slot> slots = new ArrayList<>();
        String sql = "SELECT id, service, location, starts_at FROM slots WHERE location = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, location);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    slots.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to search slots by location.", e);
        }

        return slots;
    }

    @Override
    public int save(String service, String location, LocalDateTime startsAt) {
        String sql = "INSERT INTO slots (service, location, starts_at) VALUES (?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, service);
            stmt.setString(2, location);
            stmt.setTimestamp(3, Timestamp.valueOf(startsAt));

            return stmt.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to insert slot.", e);
        }
    }

    // Helper Method to Map One ResultSet Row Into a Slot Object
    private Slot mapRow(ResultSet rs) throws SQLException {
        return new Slot(
            rs.getLong("id"),
            rs.getString("service"),
            rs.getString("location"),
            rs.getTimestamp("starts_at").toLocalDateTime()
        );
    }
}
