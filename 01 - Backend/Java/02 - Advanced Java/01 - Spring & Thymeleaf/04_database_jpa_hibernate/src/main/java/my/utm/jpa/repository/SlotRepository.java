package my.utm.jpa.repository;

import java.time.LocalDateTime;
import java.util.List;
import my.utm.jpa.model.Slot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// Spring Data JPA Repository Demonstrating CRUD, Derived Queries, and JPQL
public interface SlotRepository extends JpaRepository<Slot, Long> {

    // Derived Query Methods
    // Always use Java property names (startsAt), never SQL column names (starts_at).
    // Avoid underscores in Java field names because Spring Data JPA treats _ as property traversal.
    List<Slot> findByLocation(String location);

    List<Slot> findByServiceContaining(String text);

    List<Slot> findByServiceStartingWith(String text);

    List<Slot> findByStartsAtAfter(LocalDateTime time);

    List<Slot> findByStartsAtBefore(LocalDateTime time);

    List<Slot> findByStartsAtBetween(LocalDateTime start, LocalDateTime end);

    List<Slot> findByStartsAtGreaterThanEqual(LocalDateTime time);

    List<Slot> findByLocationAndStartsAtAfterOrderByStartsAtAsc(String location, LocalDateTime time);

    // JPQL Queries With @Query
    // Query entity class (Slot) and Java property (s.location), not SQL table or column names.
    // The + operator is only Java string concatenation for readability, not JPQL syntax.
    @Query("SELECT s FROM Slot s WHERE s.location = :loc")
    List<Slot> findAtLocation(@Param("loc") String location);

    @Query("SELECT s FROM Slot s " +
           "WHERE s.location = :loc " +
           "AND s.startsAt > :time " +
           "ORDER BY s.startsAt ASC")
    List<Slot> searchUpcomingSlots(
        @Param("loc") String location,
        @Param("time") LocalDateTime time
    );
}
