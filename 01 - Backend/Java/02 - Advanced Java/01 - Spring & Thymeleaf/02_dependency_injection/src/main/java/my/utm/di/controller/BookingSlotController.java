package my.utm.di.controller;

import my.utm.di.service.s03_complete_flow.BookingSlotService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/* ============================================================ */
/* 6.0 - Campus Booking System (CBS) Controller                 */
/* ============================================================ */

// @Controller registers this class as a singleton Spring Web MVC request handler bean.
// Keep singleton controllers stateless by avoiding mutable request-specific fields.
@Controller
public class BookingSlotController {

    private final BookingSlotService service;

    // Spring injects BookingSlotService through the single constructor at startup without requiring @Autowired.
    public BookingSlotController(BookingSlotService service) {
        this.service = service;
    }

    // Handle both root (/) and /slots requests to display available booking slots.
    @GetMapping({"/", "/slots"})
    public String viewSlots(Model model) {
        model.addAttribute("welcomeMessage", service.getWelcomeMessage());
        model.addAttribute("notificationChannel", service.getNotificationChannel());
        model.addAttribute("slots", service.getAvailableSlots());
        return "booking-slots";
    }
}
