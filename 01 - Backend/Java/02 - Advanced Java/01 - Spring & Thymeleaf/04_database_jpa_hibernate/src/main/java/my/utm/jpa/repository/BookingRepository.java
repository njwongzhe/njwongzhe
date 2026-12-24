package my.utm.jpa.repository;

import java.util.List;
import my.utm.jpa.model.Booking;
import my.utm.jpa.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data JPA Repository for Booking Entities
// The underscore traverses into nested entity properties (student.id and slot.id).
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByStudent_Id(Long studentId);

    boolean existsBySlot_IdAndStatus(Long slotId, BookingStatus status);
}
