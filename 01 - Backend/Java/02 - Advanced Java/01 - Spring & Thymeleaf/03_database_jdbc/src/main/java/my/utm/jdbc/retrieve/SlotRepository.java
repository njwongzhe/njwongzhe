package my.utm.jdbc.retrieve;

import java.util.List;
import my.utm.jdbc.model.Slot;

// Repository Contract Decoupling Services From Storage Details
public interface SlotRepository {

    List<Slot> findAll();

    List<Slot> findByLocation(String location);

    int save(String service, String location, java.time.LocalDateTime startsAt);
}
