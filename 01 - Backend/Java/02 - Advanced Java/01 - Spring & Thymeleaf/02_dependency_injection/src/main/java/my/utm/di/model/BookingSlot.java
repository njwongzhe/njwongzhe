package my.utm.di.model;

/* ============================================================ */
/* Plain Domain Model Object (POJO)                             */
/* ============================================================ */

// BookingSlot is an ordinary Java object and must not be registered as a Spring Bean.
public class BookingSlot {

    private final int id;
    private final String status;

    public BookingSlot(int id, String status) {
        this.id = id;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getStatus() {
        return status;
    }
}
