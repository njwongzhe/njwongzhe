package my.utm.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import my.utm.security.model.UserAccount;
import my.utm.security.repository.UserAccountRepository;
import my.utm.security.service.BookingService;
import my.utm.security.service.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// Lightweight Unit Tests Without Requiring a Running MySQL Server
class SpringSecurityApplicationTests {

    @Test
    void bcryptUsesRandomSaltAndVerifiesWithMatches() {
        PasswordEncoder encoder = new BCryptPasswordEncoder();

        String firstHash = encoder.encode("student123");
        String secondHash = encoder.encode("student123");

        // Random salt ensures identical raw passwords produce different hashes.
        assertNotEquals(firstHash, secondHash);
        assertTrue(encoder.matches("student123", firstHash));
        assertTrue(encoder.matches("student123", secondHash));
        assertFalse(encoder.matches("wrongPassword", firstHash));
    }

    @Test
    void customUserDetailsServiceMapsAccountAndAddsRolePrefix() {
        UserAccountRepository repository = mock(UserAccountRepository.class);
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode("student123");

        when(repository.findByUsername("student01"))
            .thenReturn(Optional.of(new UserAccount("student01", hash, "STUDENT", 1001L)));
        when(repository.findByUsername("unknown"))
            .thenReturn(Optional.empty());

        CustomUserDetailsService service = new CustomUserDetailsService(repository);
        UserDetails details = service.loadUserByUsername("student01");

        assertEquals("student01", details.getUsername());
        assertEquals(hash, details.getPassword());
        assertTrue(details.getAuthorities().stream()
            .anyMatch(authority -> "ROLE_STUDENT".equals(authority.getAuthority())));
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("unknown"));
    }

    @Test
    void bookingServiceEnforcesResourceOwnershipBeyondRbac() {
        BookingService bookingService = new BookingService();

        // Student 1002 must not be able to cancel Student 1001's booking.
        assertFalse(bookingService.cancelBooking(1L, 1002L));

        // Student 1001 can cancel their own active booking once.
        assertTrue(bookingService.cancelBooking(1L, 1001L));
        assertFalse(bookingService.cancelBooking(1L, 1001L));
    }
}
