package my.utm.jpa.service;

import java.time.LocalDateTime;
import my.utm.jpa.model.Booking;
import my.utm.jpa.model.BookingStatus;
import my.utm.jpa.model.Slot;
import my.utm.jpa.model.Student;
import my.utm.jpa.repository.BookingRepository;
import my.utm.jpa.repository.SlotRepository;
import my.utm.jpa.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Service Layer Demonstrating Transactional Booking and Cancellation Workflows
// Transactions ensure atomicity (all writes commit together or roll back together on unchecked exceptions).
@Service
public class BookingService {

    private final StudentRepository students;
    private final SlotRepository slots;
    private final BookingRepository bookings;

    public BookingService(
            StudentRepository students,
            SlotRepository slots,
            BookingRepository bookings) {
        this.students = students;
        this.slots = slots;
        this.bookings = bookings;
    }

    // Book an available future slot inside one transaction.
    @Transactional
    public boolean bookSlot(Long studentId, Long slotId) {
        Student student = students.findById(studentId).orElseThrow();
        Slot slot = slots.findById(slotId).orElseThrow();

        if (!slot.getStartsAt().isAfter(LocalDateTime.now())) {
            return false;
        }
        if (bookings.existsBySlot_IdAndStatus(slotId, BookingStatus.CONFIRMED)) {
            return false;
        }

        bookings.save(new Booking(student, slot));
        return true;
    }

    // Cancel a booking by updating its status instead of deleting historical records.
    @Transactional
    public boolean cancelBooking(Long studentId, Long bookingId) {
        Booking booking = bookings.findById(bookingId).orElseThrow();

        if (!booking.getStudent().getId().equals(studentId)) {
            return false;
        }
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            return false;
        }
        if (!booking.getSlot().getStartsAt().isAfter(LocalDateTime.now())) {
            return false;
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookings.save(booking);
        return true;
    }

    // Atomic Two-Write Example
    // If the second save throws an unchecked exception, the first save is rolled back automatically.
    @Transactional
    public Booking createSlotAndBooking(Slot slot, Student student) {
        Slot savedSlot = slots.save(slot);
        return bookings.save(new Booking(student, savedSlot));
    }
}
