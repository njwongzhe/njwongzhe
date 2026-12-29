# Spring Security (`05_spring_security`)

<br />

## 1.0 - Project Overview & Structure

This project is a simple, easy-to-read **Spring Security** reference built on top of the Campus Booking System (**CBS**). It replaces insecure manual session checks with centralized authentication, **BCrypt** password hashing, **Role-Based Access Control (RBAC)**, custom Thymeleaf login/logout, database-backed accounts (`MySQL` + `JPA`), and resource ownership verification.

> **Core Concepts & Filter Chain → Setup → `SecurityConfig` (URL Rules, Login & Logout) → BCrypt → Authentication (In-Memory & DB) → Controllers, Thymeleaf & Ownership**

```text
05_spring_security/
├── pom.xml                                             # Web MVC + Thymeleaf + Security + Data JPA + MySQL.
├── mvnw / mvnw.cmd                                     # Maven Wrapper scripts.
└── src/
    ├── main/
    │   ├── java/my/utm/security/
    │   │   ├── SpringSecurityApplication.java          # @SpringBootApplication entry point.
    │   │   ├── config/
    │   │   │   └── SecurityConfig.java                 # SecurityFilterChain, URL rules, login/logout, BCrypt.
    │   │   ├── model/
    │   │   │   ├── UserAccount.java                    # @Entity mapped to user_accounts table.
    │   │   │   └── BookingRecord.java                  # Lightweight CBS booking record for ownership demo.
    │   │   ├── repository/
    │   │   │   └── UserAccountRepository.java          # JpaRepository<UserAccount, Long> + findByUsername().
    │   │   ├── service/
    │   │   │   ├── CustomUserDetailsService.java       # Loads UserAccount from MySQL into UserDetails.
    │   │   │   └── BookingService.java                 # Resource ownership verification beyond RBAC.
    │   │   └── controller/
    │   │       ├── AuthController.java                 # Serves GET /login (Spring Security handles POST /login).
    │   │       └── CbsController.java                  # Uses trusted Authentication for routing & domain checks.
    │   └── resources/
    │       ├── application.properties                  # DataSource (cbs_db) + JPA validate + Thymeleaf settings.
    │       ├── sql/cbs_security_setup.sql              # user_accounts table DDL and BCrypt seeding notes.
    │       └── templates/
    │           ├── login.html                          # Common custom login page (param.error, param.logout).
    │           ├── slots.html                          # Role-based navigation (sec:authorize) & POST /logout.
    │           ├── bookings.html                       # Student-only bookings page with cancel action.
    │           ├── staff-slots.html                    # Staff-only consultation slot management page.
    │           └── profile.html                        # Displays authenticated username and authorities.
    └── test/
        └── java/my/utm/security/
            └── SpringSecurityApplicationTests.java     # Lightweight unit tests (no live MySQL needed).
```

<br />

## 2.0 - Security Fundamentals & Architecture

### 2.1 - Authentication vs. Authorization & Least Privilege

- **Server-Side Responsibility**: Security must always be enforced on the server, even when the browser hides restricted links or buttons.
- **Why Spring Security?** Replaces repeated manual controller checks (`if (!staffLoggedIn(session)) return "redirect:/demo-login";`) with a centralized framework for authentication, authorization, and threat protection.

| Concept | Core Question | Mechanism | Failure Result |
| :--- | :--- | :--- | :--- |
| **Authentication** | *Who are you?* | Verifies identity via credentials (username & password) | Login failed (`/login?error`) |
| **Authorization** | *What may you do?* | Checks permissions/roles of the authenticated user | Access denied (`HTTP 403`) |

- **Principle of Least Privilege**: Grant only the permissions needed for each role (`STUDENT`, `STAFF`, `ADMIN`). Roles simplify access control, but **resource ownership checks** are still necessary (e.g., a student must only cancel their own booking).

<br />

### 2.2 - How `SecurityFilterChain` Intercepts Requests

Servlet filters intercept HTTP requests **before** `DispatcherServlet` dispatches them to controllers:

```text
Browser ──► DelegatingFilterProxy ──► FilterChainProxy ──► Selected SecurityFilterChain
                                                             │ (1) SecurityContext
                                                             │ (2) Authentication
                                                             │ (3) Authorization
                                                 ┌───────────┴───────────┐
                                                 ▼ Permitted             ▼ Refused / Handled
                          DispatcherServlet → Controller → Service   Login redirect / HTTP 403
```

| Key Filter *(configured via `HttpSecurity`)* | Responsibility |
| :--- | :--- |
| `SecurityContextHolderFilter` | Makes `SecurityContext` available throughout request processing |
| `UsernamePasswordAuthenticationFilter` | Processes form-based login credentials (`POST /login`) |
| `LogoutFilter` | Processes logout requests (`POST /logout`) |
| `ExceptionTranslationFilter` | Handles authentication and access-denied exceptions (redirect / 403) |
| `AuthorizationFilter` | Enforces configured URL and role access rules |

<br />

## 3.0 - Environment Setup

### 3.1 - Add Dependencies (`pom.xml`) & Default Behaviour

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<dependency>
    <groupId>org.thymeleaf.extras</groupId>
    <artifactId>thymeleaf-extras-springsecurity6</artifactId>
</dependency>
```

- **Default Spring Boot Behaviour** (with no custom `SecurityConfig`): All endpoints are protected automatically and redirect to a generated login page; default username is `user`, and a generated development password prints in the console (`Using generated security password: ...`).

<br />

### 3.2 - Database Table & Configuration (`application.properties`)

Reuse `cbs_db` from `04_database_jpa_hibernate` and add the `user_accounts` table ([cbs_security_setup.sql](./src/main/resources/sql/cbs_security_setup.sql)):

```sql
CREATE TABLE IF NOT EXISTS user_accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(60) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    domain_id BIGINT NULL
);
```

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/cbs_db
spring.datasource.username=cbs_user
spring.datasource.password=${CBS_DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=validate
```

<br />

## 4.0 - Security Configuration (`SecurityConfig`)

- **`@EnableWebSecurity`**: Spring Boot auto-enables web security as soon as `spring-boot-starter-security` is in `pom.xml`, but adding `@EnableWebSecurity` explicitly marks this as the security configuration class.
- **Two Built-In Spring Security Services Registered as `@Bean`**:
  - **`SecurityFilterChain`**: Spring Security's core HTTP filter pipeline, built at startup from `HttpSecurity` (`http.build()`) and applied to every incoming request.
  - **`PasswordEncoder`** (`BCryptPasswordEncoder`): Spring Security's password hashing and verification service used during account creation and login.

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // 5.1: URL-Based Authorization Rules
        http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/login", "/css/**", "/js/**").permitAll()
            .requestMatchers(HttpMethod.POST, "/slots/{slotId}/book").hasRole("STUDENT")
            .requestMatchers(HttpMethod.GET, "/slots").hasAnyRole("STUDENT", "STAFF")
            .requestMatchers("/booking", "/bookings/**", "/delete").hasRole("STUDENT")
            .requestMatchers("/staff/**").hasRole("STAFF")
            .requestMatchers("/", "/profile").authenticated()
            .anyRequest().denyAll()
        );

        // 5.2: Custom Form Login
        http.formLogin(form -> form
            .loginPage("/login")
            .defaultSuccessUrl("/", true)
            .failureUrl("/login?error")
            .permitAll()
        );

        // 5.3: Logout Configuration
        http.logout(logout -> logout
            .logoutSuccessUrl("/login?logout")
            .permitAll()
        );

        return http.build();
    }

    // 6.0: Password Hashing Service
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

Full code: [SecurityConfig.java](./src/main/java/my/utm/security/config/SecurityConfig.java)

<br />

## 5.0 - `SecurityFilterChain` Configuration

### 5.1 - URL-Based Authorization (`authorizeHttpRequests`)

`authorizeHttpRequests` defines **who can access which URLs** (Role-Based Access Control / RBAC) before any request reaches a controller.

- **Rule Evaluation Order**:
  1. **First matching rule wins.**
  2. Put specific, sensitive write operations (`HttpMethod.POST`) before broader patterns.
  3. End with `.anyRequest().denyAll()` to deny unlisted endpoints by default.
- **`requestMatchers(...)`**: Selects specific paths (`"/staff/**"`) or HTTP method + path (`HttpMethod.POST, "/slots/{slotId}/book"`).

```java
http.authorizeHttpRequests(auth -> auth
    // Match path only and allow all users (including unauthenticated guests).
    .requestMatchers("/login", "/css/**", "/js/**").permitAll()

    // Match both HTTP method and path; allow only the STUDENT role.
    .requestMatchers(HttpMethod.POST, "/slots/{slotId}/book").hasRole("STUDENT")

    // Match GET /slots and allow any of the specified roles.
    .requestMatchers(HttpMethod.GET, "/slots").hasAnyRole("STUDENT", "STAFF")

    // Restrict student booking routes to STUDENT and staff routes to STAFF.
    .requestMatchers("/booking", "/bookings/**", "/delete").hasRole("STUDENT")
    .requestMatchers("/staff/**").hasRole("STAFF")

    // Allow any authenticated user regardless of role.
    .requestMatchers("/", "/profile").authenticated()

    // Deny any unlisted endpoint by default.
    .anyRequest().denyAll()
);
```

| Rule Method | Guest | Authenticated User | Key Note |
| :--- | :--- | :--- | :--- |
| `permitAll()` | Allowed | Allowed | Still passes through the security filter chain |
| `authenticated()` | Denied (`302`) | Allowed (any role) | Requires login; no specific role needed |
| `hasRole("STAFF")` | Denied (`302`) | Allowed if `ROLE_STAFF` | Equivalent to `hasAuthority("ROLE_STAFF")` |
| `hasAnyRole("STUDENT", "STAFF")` | Denied (`302`) | Allowed if either matches | **Never** include the `ROLE_` prefix in `hasRole()` or `roles()` |

<br />

### 5.2 - Custom Login (`formLogin`)

- Use `http.formLogin(Customizer.withDefaults())` for Spring Security's default generated login page during early testing.
- Spring Security also supports other authentication mechanisms beyond `formLogin`, such as HTTP Basic, OAuth2/OIDC, and stateless token-based (JWT) authentication.

```java
http.formLogin(form -> form
    // Route path matching @GetMapping("/login") in AuthController.
    .loginPage("/login")
    // Always redirect to "/" after a successful login.
    .defaultSuccessUrl("/", true)
    // Redirect back with ?error query parameter when credentials fail.
    .failureUrl("/login?error")
    // Allow unauthenticated users to access the login endpoints.
    .permitAll()
);
```

- **`GET /login`**: Handled by `AuthController` to render the custom Thymeleaf `login.html` view (one shared page for students and staff).
- **`POST /login`**: Handled automatically by Spring Security's `UsernamePasswordAuthenticationFilter`. Remove any old `POST /demo-login` handler and **never** add a `POST /login` controller.

```java
// AuthController.java (Handles GET /login Only)
@Controller
public class AuthController {

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }
}
```

Full code: [AuthController.java](./src/main/java/my/utm/security/controller/AuthController.java)

<br />

### 5.3 - Logout (`logout`)

- **`POST /logout`**: Handled automatically by Spring Security's `LogoutFilter` (no Controller needed), which clears the `SecurityContext` and invalidates the HTTP session. Remove any previous custom logout controller.
- After logout, Spring Security redirects to `GET /login?logout` (routed to `AuthController`'s `@GetMapping("/login")`), where `${param.logout}` in `login.html` triggers the confirmation message.

```java
http.logout(logout -> logout
    // Redirect to /login?logout so login.html displays the logout confirmation message.
    .logoutSuccessUrl("/login?logout")
    // Allow access to the logout redirect flow without requiring re-authentication.
    .permitAll()
);
```

<br />

### 5.4 - Thymeleaf UI (`login.html` & Logout Form)

| Trigger | Configured In `SecurityConfig` | Redirect URL | Thymeleaf Condition |
| :--- | :--- | :--- | :--- |
| Wrong credentials (`5.2`) | `.failureUrl("/login?error")` | `GET /login?error` | `th:if="${param.error}"` |
| Logout succeeded (`5.3`) | `.logoutSuccessUrl("/login?logout")` | `GET /login?logout` | `th:if="${param.logout}"` |

```html
<!-- Login Page (login.html) -->
<!-- Shown when redirected to /login?error after failed authentication. -->
<p th:if="${param.error}">Invalid username or password.</p>
<!-- Shown when redirected to /login?logout after successful logout. -->
<p th:if="${param.logout}">You have been logged out.</p>

<!-- Spring Security intercepts POST /login using the default username and password fields. -->
<form th:action="@{/login}" method="post">
    <input name="username" required>
    <input type="password" name="password" required>
    <button type="submit">Login</button>
</form>
```

```html
<!-- Authenticated Pages (e.g., slots.html) -->
<!-- Spring Security intercepts POST /logout via LogoutFilter with no controller required. -->
<form th:action="@{/logout}" method="post">
    <button type="submit">Logout</button>
</form>
```

Full code: [login.html](./src/main/resources/templates/login.html) & [slots.html](./src/main/resources/templates/slots.html)

<br />

## 6.0 - `PasswordEncoder` (`BCryptPasswordEncoder`)

### 6.1 - Hashing vs. Encryption

Never store or log plain-text passwords—database exposure immediately compromises user accounts and reused passwords across other systems.

| Aspect | Encryption | Password Hashing |
| :--- | :--- | :--- |
| **Direction** | Two-way (reversible with a key) | One-way (no normal decryption) |
| **Use Case** | Data that must be recovered later | Verifying submitted passwords against stored hashes |

<br />

### 6.2 - `encode()` vs. `matches()`

- **Random Salt**: Identical raw passwords produce different hashes every time.
- **Adjustable Work Factor**: Makes large-scale password guessing expensive.
- **Common Trap**: Never call `encode()` again during login and compare hash strings with `.equals()`—the random salt causes every hash to differ. Always use `matches()` and keep the same `PasswordEncoder` for account creation and login.

```java
// Account creation: hash raw password before saving to the database.
String storedHash = encoder.encode("student123");

// User login: verify raw password against the stored BCrypt hash.
boolean valid = encoder.matches("student123", storedHash);
```

<br />

## 7.0 - User Authentication (In-Memory & Database-Backed)

### 7.1 - Form-Based Authentication Process

The MVC controller never verifies passwords; `DaoAuthenticationProvider` coordinates loading and verification:

```text
POST /login ──► AuthenticationFilter ──► AuthenticationManager ──► DaoAuthenticationProvider
                                                                     ├── 1. UserDetailsService.loadUserByUsername() → UserDetails
                                                                     └── 2. PasswordEncoder.matches(raw, hash) → true / false
                                                                   ──► Success: establish SecurityContext | Failure: login error
```

<br />

### 7.2 - Key Comparisons

#### 7.2.1 - In-Memory vs. Database-Backed Accounts

| Aspect | In-Memory Accounts (`7.3`) | Database-Backed Accounts (`7.4`) |
| :--- | :--- | :--- |
| **Storage** | Application memory | Persistent MySQL `user_accounts` table |
| **Account Creation** | Predefined in configuration | Account management service (`encode()` before `save()`) |
| **Restart** | Runtime changes lost | Records retained |
| **Best Use** | Learning, prototyping, and automated tests | Persistent user management |

<br />

#### 7.2.2 - `UserAccount` (JPA Entity) vs. `UserDetails` (Security Interface)

| Aspect | `UserAccount` (JPA Entity) | `UserDetails` (Security Interface) |
| :--- | :--- | :--- |
| **Purpose** | Represents a database row (`user_accounts`) | Represents account info used by Spring Security |
| **Managed By** | JPA and Hibernate | Spring Security authentication pipeline |
| **Contents** | Domain attributes (e.g., `domainId`, `username`, `passwordHash`, `role`) | Username, stored password hash, authorities, and account status flags |

- The JPA entity (`UserAccount`) **does not** need to implement `UserDetails` directly.

<br />

### 7.3 - Stage 1: In-Memory Authentication (Prototyping)

Use `InMemoryUserDetailsManager` (Spring Security's built-in implementation of `UserDetailsService`) to test security rules without a database. No custom class is needed here.

- **Remove When Migrating**: Remove this in-memory `UserDetailsService` `@Bean` when adding `CustomUserDetailsService` (`7.4`), because Spring Security expects a single `UserDetailsService` bean under the default single-provider configuration.
- **Not for Production User Accounts**: Hard-coded credentials are for prototyping, learning, and automated tests only (no dynamic registration/password updates, lost on restart, and not shared across instances).
- **Passwords Are Still Hashed**: Always wrap raw passwords with `encoder.encode(...)` even in memory.

```java
@Bean
public UserDetailsService userDetailsService(PasswordEncoder encoder) {
    UserDetails student = User.withUsername("student")
        .password(encoder.encode("student123"))
        .roles("STUDENT")
        .build();
    UserDetails staff = User.withUsername("staff")
        .password(encoder.encode("staff123"))
        .roles("STAFF")
        .build();
    return new InMemoryUserDetailsManager(student, staff);
}
```

<br />

### 7.4 - Stage 2: Database-Backed Authentication (JPA + MySQL)

- **Store Role Names Without Prefix**: Store `STUDENT` / `STAFF` in the database; `.roles(...)` adds `ROLE_` automatically.

```java
// UserAccount.java (JPA Entity)
@Entity
@Table(name = "user_accounts")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    // Stored as "STUDENT" or "STAFF" without the ROLE_ prefix.
    @Column(nullable = false)
    private String role;

    // Server-side link to the corresponding Student or Staff record.
    @Column(name = "domain_id")
    private Long domainId;
}
```

- **Derived Query Lookup *(from `04_database_jpa_hibernate`)*:** Provide `findByUsername(...)` so Spring Security can retrieve the matching account during login.

```java
// UserAccountRepository.java (Spring Data JPA Repository)
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByUsername(String username);
}
```

- **Why Implement `UserDetailsService` Yourself?**: `UserDetailsService` is a built-in Spring Security interface. Unlike `InMemoryUserDetailsManager` (`7.3`), Spring Security does not know your database table, entity class, or column names, so you write `CustomUserDetailsService implements UserDetailsService` to bridge your repository and `UserDetails`.
- **`CustomUserDetailsService` Responsibility**: Only **loads** the user by username and converts `UserAccount` into `UserDetails`. `DaoAuthenticationProvider` performs the password check using `BCryptPasswordEncoder`.
- **`UserDetails` Is Still Used Here**: Only the *in-memory* `UserDetailsService` `@Bean` from `7.3` is removed—`UserDetails` itself remains the standard return type for database-backed authentication.

```java
// CustomUserDetailsService.java (Loads UserAccount into UserDetails)
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserAccountRepository repository;

    public CustomUserDetailsService(UserAccountRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        UserAccount account = repository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Return the same UserDetails format as in-memory authentication (7.3).
        return User.withUsername(account.getUsername())
            .password(account.getPasswordHash())
            .roles(account.getRole())
            .build();
    }
}
```

Full code: [UserAccount.java](./src/main/java/my/utm/security/model/UserAccount.java), [UserAccountRepository.java](./src/main/java/my/utm/security/repository/UserAccountRepository.java), & [CustomUserDetailsService.java](./src/main/java/my/utm/security/service/CustomUserDetailsService.java)

<br />

## 8.0 - Authenticated Identity, Thymeleaf & Resource Ownership

### 8.1 - Accessing Authenticated User Info (`Authentication`)

Replace manual `session.getAttribute("student")` lookups with Spring Security's trusted `Authentication` parameter:

- `auth.getName()`: Authenticated username.
- `auth.getPrincipal()`: Object representing the current user.
- `auth.getAuthorities()`: Granted roles and permissions (e.g., route `/` to `/staff/slots` for `ROLE_STAFF` and `/slots` for `ROLE_STUDENT`).
- **Security Rule**: Resolve the authenticated username to its server-side Student/Staff ID. **Never** trust a user-editable `studentId` or `username` from request parameters.

```java
@GetMapping("/profile")
public String profile(Authentication auth, Model model) {
    model.addAttribute("username", auth.getName());
    model.addAttribute("authorities", auth.getAuthorities());
    return "profile";
}
```

Full code: [CbsController.java](./src/main/java/my/utm/security/controller/CbsController.java)

<br />

### 8.2 - Role-Based Rendering in Thymeleaf (`sec:authorize`)

Declare `xmlns:sec="http://www.thymeleaf.org/extras/spring-security"` in the `<html>` tag. Hiding a link only changes the UI—the server must still enforce URL authorization.

```html
<!-- Role-Based Navigation (slots.html) -->
<!-- Render links based on the authenticated user's roles for UI convenience only. -->
<nav>
    <a th:href="@{/slots}">View Slots</a>

    <!-- Visible only to users granted ROLE_STUDENT. -->
    <a sec:authorize="hasRole('STUDENT')" th:href="@{/bookings}">My Bookings</a>

    <!-- Visible only to users granted ROLE_STAFF. -->
    <a sec:authorize="hasRole('STAFF')" th:href="@{/staff/slots}">Manage Slots</a>
</nav>
```

Full code: [slots.html](./src/main/resources/templates/slots.html)

<br />

### 8.3 - Beyond RBAC: Resource Ownership Checks

Having `ROLE_STUDENT` does not prove a specific booking belongs to the logged-in student. Derive `studentId` from trusted `Authentication`, then check ownership and business rules in the service layer:

```text
Cancel Request ──► STUDENT role? ──► Booking belongs to current user? ──► Cancellation allowed? ──► Cancel Booking
```

```java
if (!selectedBooking.getStudentId().equals(studentId)) {
    return false;
}
```

Full code: [BookingService.java](./src/main/java/my/utm/security/service/BookingService.java)

<br />

## 9.0 - Quickstart & Verification

Run the unit tests (does not require a live MySQL server):

```bash
.\mvnw.cmd test
```

Run the Spring Boot app (requires MySQL running with [cbs_security_setup.sql](./src/main/resources/sql/cbs_security_setup.sql) applied and `CBS_DB_PASSWORD` set):

```bash
.\mvnw.cmd spring-boot:run
```

### Verification Checklist (Direct URLs & Roles)

| User | Request | Expected Result |
| :--- | :--- | :--- |
| Guest | `GET /login` | `200` Login page |
| Guest | `GET /staff/slots` | `302` Redirect to `/login` |
| Student | `GET /bookings` | `200` Allowed (own bookings only) |
| Student | `GET /staff/slots` | `403` Forbidden |
| Staff | `GET /staff/slots` | `200` Allowed |
| Staff | `GET /slots` | `200` Allowed |

- **Status Codes**: `200` (OK), `302` (browser redirect to login), `401` (authentication required in APIs), `403` (forbidden). Always test direct URLs, wrong credentials, logout, and both roles.
