package my.utm.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// Centralized Spring Security Configuration Class
// @EnableWebSecurity makes web security intent explicit even though Spring Boot auto-configures it.
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Configure HTTP Authorization Rules, Custom Form Login, and Logout Behaviour
    // Spring builds this SecurityFilterChain once at startup and applies it to every incoming request.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
            // Allow unauthenticated guests to access the login page and static assets.
            .requestMatchers("/login", "/css/**", "/js/**").permitAll()
            // Place specific sensitive write operations before broader read patterns.
            .requestMatchers(HttpMethod.POST, "/slots/{slotId}/book").hasRole("STUDENT")
            // Allow both students and staff to view consultation slots.
            .requestMatchers(HttpMethod.GET, "/slots").hasAnyRole("STUDENT", "STAFF")
            // Restrict student booking management endpoints to the STUDENT role.
            .requestMatchers("/booking", "/bookings/**", "/delete").hasRole("STUDENT")
            // Restrict staff management routes to the STAFF role.
            .requestMatchers("/staff/**").hasRole("STAFF")
            // Require any authenticated user for the root router and profile page.
            .requestMatchers("/", "/profile").authenticated()
            // Deny any unlisted endpoint by default because the first matching rule wins.
            .anyRequest().denyAll()
        );

        // Configure custom form login while Spring Security handles POST /login automatically.
        http.formLogin(form -> form
            .loginPage("/login")
            .defaultSuccessUrl("/", true)
            .failureUrl("/login?error")
            .permitAll()
        );

        // Configure logout so Spring Security clears the SecurityContext and invalidates the session.
        http.logout(logout -> logout
            .logoutSuccessUrl("/login?logout")
            .permitAll()
        );

        return http.build();
    }

    // Register BCryptPasswordEncoder for Salted Password Hashing and Verification
    // Use the same PasswordEncoder bean when creating accounts and verifying login credentials.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Stage 1 In-Memory Authentication Reference (Replaced by CustomUserDetailsService)
    // Remove this bean when switching to database-backed authentication via CustomUserDetailsService.
    // @Bean
    // public UserDetailsService userDetailsService(PasswordEncoder encoder) {
    //     UserDetails student = User.withUsername("student")
    //         .password(encoder.encode("student123"))
    //         .roles("STUDENT")
    //         .build();
    //     UserDetails staff = User.withUsername("staff")
    //         .password(encoder.encode("staff123"))
    //         .roles("STAFF")
    //         .build();
    //     return new InMemoryUserDetailsManager(student, staff);
    // }
}
