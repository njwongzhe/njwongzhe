package my.utm.security.repository;

import java.util.Optional;
import my.utm.security.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data JPA Repository for Persistent User Accounts
// Provides inherited CRUD operations plus derived username lookup for authentication.
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    // Load a user account by its unique username during form login.
    Optional<UserAccount> findByUsername(String username);
}
