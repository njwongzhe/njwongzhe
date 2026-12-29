package my.utm.security.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Persistent UserAccount Entity Mapped to the user_accounts Table
// This JPA entity does not need to implement Spring Security's UserDetails interface directly.
@Entity
@Table(name = "user_accounts")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Require a unique username for authentication lookup.
    @Column(nullable = false, unique = true)
    private String username;

    // Store only the BCrypt password hash and never a plain-text password.
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    // Store the role name such as STUDENT or STAFF without the ROLE_ prefix.
    @Column(nullable = false)
    private String role;

    // Link each login account to its corresponding server-side Student or Staff domain ID.
    @Column(name = "domain_id")
    private Long domainId;

    // JPA requires a public or protected no-argument constructor.
    protected UserAccount() {
    }

    public UserAccount(String username, String passwordHash, String role, Long domainId) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.domainId = domainId;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Long getDomainId() {
        return domainId;
    }

    public void setDomainId(Long domainId) {
        this.domainId = domainId;
    }
}
