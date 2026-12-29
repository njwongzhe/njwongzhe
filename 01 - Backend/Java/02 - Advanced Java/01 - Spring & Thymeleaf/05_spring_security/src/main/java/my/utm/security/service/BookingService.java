package my.utm.security.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import my.utm.security.model.BookingRecord;
import org.springframework.stereotype.Service;

// Service Layer Demonstrating Resource Ownership Checks Beyond RBAC
// Even after Spring Security verifies ROLE_STUDENT, the service must confirm booking ownership.
@Service
public class BookingService {

    private final Map<Long, BookingRecord> bookings = new LinkedHashMap<>();

    public BookingService() {
        bookings.put(1L, new BookingRecord(1L, 1001L, "Java Clinic - Lab A"));
        bookings.put(2L, new BookingRecord(2L, 1002L, "Project Clinic - Lab B"));
    }

    // Return only bookings owned by the authenticated student.
    public List<BookingRecord> findByStudentId(Long studentId) {
        return bookings.values().stream()
            .filter(booking -> booking.getStudentId().equals(studentId))
            .toList();
    }

    // Cancel a booking only when it exists, belongs to the authenticated student, and is still active.
    public boolean cancelBooking(Long bookingId, Long studentId) {
        BookingRecord selectedBooking = bookings.get(bookingId);
        if (selectedBooking == null) {
            return false;
        }
        if (!selectedBooking.getStudentId().equals(studentId)) {
            return false;
        }
        if (selectedBooking.isCancelled()) {
            return false;
        }

        selectedBooking.cancel();
        return true;
    }
}
