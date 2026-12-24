package my.utm.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import my.utm.jdbc.model.Slot;
import org.junit.jupiter.api.Test;

// Lightweight Unit Test Without Requiring a Running MySQL Server
class DatabaseJdbcApplicationTests {

    @Test
    void slotStoresFieldsAndFormatsToString() {
        LocalDateTime startsAt = LocalDateTime.of(2026, 12, 26, 10, 0);
        Slot slot = new Slot(101L, "Java Clinic", "Lab A", startsAt);

        assertEquals(101L, slot.getId());
        assertEquals("Java Clinic", slot.getService());
        assertEquals("Lab A", slot.getLocation());
        assertEquals(startsAt, slot.getStartsAt());
        assertEquals("101 | Java Clinic | Lab A | 2026-12-26T10:00", slot.toString());
    }
}
