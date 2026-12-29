package my.utm.security.service;

import my.utm.security.model.UserAccount;
import my.utm.security.repository.UserAccountRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// Database-Backed UserDetailsService Implementation
// Loads account records from MySQL and converts them into Spring Security UserDetails objects.
// Password verification is performed separately by DaoAuthenticationProvider using PasswordEncoder.
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserAccountRepository repository;

    public CustomUserDetailsService(UserAccountRepository repository) {
        this.repository = repository;
    }

    // Retrieve the stored account by username and map it to a Spring Security UserDetails instance.
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAccount account = repository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // roles(...) automatically prefixes the stored role name with ROLE_.
        return User.withUsername(account.getUsername())
            .password(account.getPasswordHash())
            .roles(account.getRole())
            .build();
    }
}
