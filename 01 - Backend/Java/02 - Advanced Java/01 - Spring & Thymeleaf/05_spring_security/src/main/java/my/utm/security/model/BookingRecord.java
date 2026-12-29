package my.utm.security.model;

// Lightweight CBS Booking Record for Resource Ownership Demonstration
// Roles alone cannot prove that a specific booking belongs to the authenticated student.
public class BookingRecord {

    private final Long id;
    private final Long studentId;
    private final String slotTitle;
    private boolean cancelled;

    public BookingRecord(Long id, Long studentId, String slotTitle) {
        this.id = id;
        this.studentId = studentId;
        this.slotTitle = slotTitle;
        this.cancelled = false;
    }

    public Long getId() {
        return id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public String getSlotTitle() {
        return slotTitle;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void cancel() {
        this.cancelled = true;
    }
}
