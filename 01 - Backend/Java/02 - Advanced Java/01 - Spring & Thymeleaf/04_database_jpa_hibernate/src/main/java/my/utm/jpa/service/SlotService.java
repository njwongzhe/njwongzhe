package my.utm.jpa.service;

import java.time.LocalDateTime;
import java.util.List;
import my.utm.jpa.model.Slot;
import my.utm.jpa.repository.SlotRepository;
import org.springframework.stereotype.Service;

// Service Layer Demonstrating Inherited CRUD and Query Methods via SlotRepository
@Service
public class SlotService {

    private final SlotRepository slots;

    // Receive the Spring-generated repository proxy through constructor injection.
    public SlotService(SlotRepository slots) {
        this.slots = slots;
    }

    // Create a new slot (id is null before save and populated after INSERT).
    public Slot createSlot(String service, String location, LocalDateTime startsAt) {
        return slots.save(new Slot(service, location, startsAt));
    }

    // Read all slots.
    public List<Slot> findAllSlots() {
        return slots.findAll();
    }

    // Read one slot by primary key.
    public Slot findSlot(Long id) {
        return slots.findById(id).orElse(null);
    }

    // Update an existing slot by retrieving, modifying, and saving it.
    public boolean updateLocation(Long id, String newLocation) {
        Slot slot = slots.findById(id).orElse(null);
        if (slot == null) {
            return false;
        }
        slot.setLocation(newLocation);
        slots.save(slot);
        return true;
    }

    // Delete an unreferenced test slot safely.
    public boolean deleteSlot(Long id) {
        if (!slots.existsById(id)) {
            return false;
        }
        slots.deleteById(id);
        return true;
    }

    // Search upcoming slots at a specific location using JPQL.
    public List<Slot> findUpcomingAtLocation(String location) {
        return slots.searchUpcomingSlots(location, LocalDateTime.now());
    }
}
