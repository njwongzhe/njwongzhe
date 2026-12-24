package my.utm.di.service.s03_complete_flow;

import my.utm.di.model.BookingSlot;
import my.utm.di.repository.BookingSlotRepository;
import my.utm.di.service.s01_explicit_bean.CampusAnnouncementClient;
import my.utm.di.service.s02_primary_qualifier.NotificationService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/* ============================================================ */
/* 6.0 - Complete Flow & Constructor Injection                  */
/* ============================================================ */

// @Service marks this class as a Spring-managed business logic bean.
@Service
public class BookingSlotService {

    private final BookingSlotRepository repository;
    private final NotificationService notificationService;
    private final CampusAnnouncementClient announcementClient;

    // Single constructor: @Autowired is optional (omitting it is standard).
    // @Qualifier("smsNotification") overrides @Primary to select SmsNotification explicitly.
    public BookingSlotService(
        BookingSlotRepository repository,
        @Qualifier("smsNotification") NotificationService notificationService,
        CampusAnnouncementClient announcementClient
    ) {
        this.repository = repository;
        this.notificationService = notificationService;
        this.announcementClient = announcementClient;
    }

    // Apply the business rule to return only booking slots marked as "Available".
    public List<BookingSlot> getAvailableSlots() {
        List<BookingSlot> available = new ArrayList<>();
        for (BookingSlot slot : repository.findAll()) {
            if ("Available".equals(slot.getStatus())) {
                available.add(slot);
            }
        }
        return available;
    }

    public String getNotificationChannel() {
        return notificationService.getChannelInfo();
    }

    public String getWelcomeMessage() {
        return announcementClient.getWelcomeMessage();
    }
}
