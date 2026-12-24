package my.utm.di.repository;

import my.utm.di.model.BookingSlot;
import org.springframework.stereotype.Repository;

import java.util.List;

/* ============================================================ */
/* Data Access Layer                                            */
/* ============================================================ */

// @Repository marks this class as a Spring-managed data access bean.
@Repository
public class BookingSlotRepository {

    // Return sample booking slot records instead of querying an external database.
    public List<BookingSlot> findAll() {
        return List.of(
            new BookingSlot(1, "Available"),
            new BookingSlot(2, "Booked"),
            new BookingSlot(3, "Available")
        );
    }
}
