package my.utm.di;

import my.utm.di.model.BookingSlot;
import my.utm.di.repository.BookingSlotRepository;
import my.utm.di.service.s01_explicit_bean.CampusAnnouncementClient;
import my.utm.di.service.s02_primary_qualifier.EmailNotification;
import my.utm.di.service.s03_complete_flow.BookingSlotService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/* ============================================================ */
/* Spring Boot Context And Unit Tests                           */
/* ============================================================ */

@SpringBootTest
class DependencyInjectionApplicationTests {

    // Verify the Spring IoC Container starts and wires all beans without conflicts.
    @Test
    void contextLoads() {
    }

    // Demonstrate that constructor injection enables isolated unit testing without starting Spring.
    @Test
    void bookingSlotServiceReturnsOnlyAvailableSlots() {
        BookingSlotService service = new BookingSlotService(
            new BookingSlotRepository(),
            new EmailNotification(),
            new CampusAnnouncementClient(new RestTemplate())
        );

        List<BookingSlot> available = service.getAvailableSlots();
        assertEquals(2, available.size());
        assertEquals(1, available.get(0).getId());
        assertEquals(3, available.get(1).getId());
    }
}
