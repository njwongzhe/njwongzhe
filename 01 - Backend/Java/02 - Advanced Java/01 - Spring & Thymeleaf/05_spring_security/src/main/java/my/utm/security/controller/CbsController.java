package my.utm.security.controller;

import my.utm.security.model.UserAccount;
import my.utm.security.repository.UserAccountRepository;
import my.utm.security.service.BookingService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

// CBS Application Controller Using Trusted Spring Security Authentication
// Replaces manual session attributes with the Authentication object managed by Spring Security.
@Controller
public class CbsController {

    private final UserAccountRepository userAccounts;
    private final BookingService bookingService;

    public CbsController(UserAccountRepository userAccounts, BookingService bookingService) {
        this.userAccounts = userAccounts;
        this.bookingService = bookingService;
    }

    // Route authenticated users to their role-specific landing page after login.
    @GetMapping("/")
    public String routeHome(Authentication auth) {
        boolean isStaff = auth.getAuthorities().stream()
            .anyMatch(authority -> "ROLE_STAFF".equals(authority.getAuthority()));
        return isStaff ? "redirect:/staff/slots" : "redirect:/slots";
    }

    // Display trusted authenticated username and granted authorities on the profile page.
    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        model.addAttribute("username", auth.getName());
        model.addAttribute("authorities", auth.getAuthorities());
        return "profile";
    }

    // Display consultation slots for both authenticated students and staff.
    @GetMapping("/slots")
    public String viewSlots(Authentication auth, Model model) {
        model.addAttribute("username", auth.getName());
        return "slots";
    }

    // Handle student-only slot booking requests protected by HttpMethod.POST rules.
    @PostMapping("/slots/{slotId}/book")
    public String bookSlot(@PathVariable Long slotId, Authentication auth) {
        return "redirect:/bookings";
    }

    // Display only the authenticated student's own bookings.
    @GetMapping("/bookings")
    public String viewBookings(Authentication auth, Model model) {
        Long studentId = resolveStudentDomainId(auth);
        model.addAttribute("username", auth.getName());
        model.addAttribute("bookings", bookingService.findByStudentId(studentId));
        return "bookings";
    }

    // Derive studentId from trusted Authentication before performing ownership verification.
    @PostMapping("/bookings/{bookingId}/cancel")
    public String cancelBooking(@PathVariable Long bookingId, Authentication auth) {
        Long studentId = resolveStudentDomainId(auth);
        bookingService.cancelBooking(bookingId, studentId);
        return "redirect:/bookings";
    }

    // Display staff-only consultation slot management page.
    @GetMapping("/staff/slots")
    public String manageStaffSlots(Authentication auth, Model model) {
        model.addAttribute("username", auth.getName());
        return "staff-slots";
    }

    // Resolve the authenticated username to its server-side Student ID rather than trusting request parameters.
    private Long resolveStudentDomainId(Authentication auth) {
        return userAccounts.findByUsername(auth.getName())
            .map(UserAccount::getDomainId)
            .orElse(-1L);
    }
}
