package my.utm.jpa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import my.utm.jpa.model.Booking;
import my.utm.jpa.model.BookingStatus;
import my.utm.jpa.model.Slot;
import my.utm.jpa.model.SlotStatus;
import my.utm.jpa.model.Student;
import org.junit.jupiter.api.Test;

// Lightweight Unit Test Without Requiring a Running MySQL Server
class DatabaseJpaApplicationTests {

    @Test
    void slotTransientStatusControlsBookableCheck() {
        Slot slot = new Slot("Java Clinic", "Lab A", LocalDateTime.of(2026, 12, 26, 10, 0));

        slot.setStatus(SlotStatus.AVAILABLE);
        assertTrue(slot.isBookable());

        slot.setStatus(SlotStatus.BOOKED);
        assertFalse(slot.isBookable());
    }

    @Test
    void newBookingDefaultsToConfirmedAndLinksStudentAndSlot() {
        Student student = new Student("Ali bin Ahmad", "A22EC0001");
        Slot slot = new Slot("Project Clinic", "Lab B", LocalDateTime.of(2026, 12, 27, 11, 0));

        Booking booking = new Booking(student, slot);

        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals(student, booking.getStudent());
        assertEquals(slot, booking.getSlot());
    }
}
