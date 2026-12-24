package my.utm.jdbc.model;

import java.time.LocalDateTime;

// Domain Model Representing One Row in the Slots Table
public class Slot {

    private final long id;
    private final String service;
    private final String location;
    private final LocalDateTime startsAt;

    public Slot(long id, String service, String location, LocalDateTime startsAt) {
        this.id = id;
        this.service = service;
        this.location = location;
        this.startsAt = startsAt;
    }

    public long getId() {
        return id;
    }

    public String getService() {
        return service;
    }

    public String getLocation() {
        return location;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    @Override
    public String toString() {
        return id + " | " + service + " | " + location + " | " + startsAt;
    }
}
