# Dependency Injection & IoC (`02_dependency_injection`)

<br />

## 1.0 - Project Overview

This project is a beginner-friendly Spring Web MVC and Thymeleaf reference focused on **Inversion of Control (IoC)** and **Dependency Injection (DI)**. It uses a simplified Campus Booking System (**CBS**) flow (`BookingSlotController → BookingSlotService → BookingSlotRepository`) to demonstrate how the Spring IoC Container registers, wires, and manages application components.

<br />

## 2.0 - Project Structure

```text
02_dependency_injection/
├── pom.xml                                  # Maven build and starter dependencies.
├── mvnw / mvnw.cmd                          # Maven Wrapper scripts for zero-install builds.
└── src/
    ├── main/
    │   ├── java/my/utm/di/
    │   │   ├── DependencyInjectionApplication.java  # @SpringBootApplication & component scan root.
    │   │   ├── config/AppConfig.java                # @Configuration + @Bean explicit registration.
    │   │   ├── controller/BookingSlotController.java# Constructor injection & /slots endpoint.
    │   │   ├── service/
    │   │   │   ├── s01_explicit_bean/
    │   │   │   │   └── CampusAnnouncementClient.java# 4.3: Consumes RestTemplate registered via @Bean.
    │   │   │   ├── s02_primary_qualifier/
    │   │   │   │   ├── NotificationService.java     # 5.2: Shared notification interface.
    │   │   │   │   ├── EmailNotification.java       # 5.2: @Primary bean ("emailNotification").
    │   │   │   │   └── SmsNotification.java         # 5.2: Named @Service("smsNotification") bean.
    │   │   │   └── s03_complete_flow/
    │   │   │       └── BookingSlotService.java      # 6.0: Complete flow, business rules & @Qualifier.
    │   │   ├── repository/BookingSlotRepository.java# @Repository providing sample slot data.
    │   │   └── model/BookingSlot.java               # Plain Java object (POJO), not a Spring Bean.
    │   └── resources/
    │       ├── application.properties               # Server and Thymeleaf settings.
    │       └── templates/booking-slots.html         # Displays available slots (IDs 1 and 3).
    └── test/
        └── java/my/utm/di/DependencyInjectionApplicationTests.java
```

<br />

## 3.0 - Core Concepts

### 3.1 - Dependency

- An object or component that another object requires to perform its responsibilities (declaring a field expresses a dependency; it does not create it).
```java
public class BookingController {
    // BookingController is the dependent component; BookingService is its dependency.
    private BookingService service;
}
```

<br />

### 3.2 - Traditional Approach

- The consumer constructs its own dependencies internally with `new`, making it hard to swap implementations, duplicate-prone, and difficult to unit test in isolation.
```java
public class BookingController {
    private BookingService service = new BookingService();

    public void book() {
        service.createBooking();
    }
}
```

<br />

### 3.2 - Dependency Injection (DI) & Manual Wiring

- **Dependency Injection (DI)** : A design technique (not exclusive to Spring) where an object receives its dependencies from an external provider rather than creating them itself.
  - **Benefits**: Loose coupling, maintainability, testability (easy test doubles), flexibility, separation of concerns, and centralized management.
```java
// 1. Consumer declares the required dependency in its constructor (no "new" inside).
public class BookingController {
    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }
}

// 2. Manual DI in plain Java: external code creates and supplies the service.
BookingService service = new BookingService();
BookingController controller = new BookingController(service);
```

<br />

### 3.3 - Three Common Injection Techniques

- **Constructor Injection** : Supplies dependencies when the object is created; supports `private final` fields and makes required dependencies explicit (preferred for mandatory dependencies).
```java
public class BookingController {
    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }
}

// Manual injection
BookingService service = new BookingService();
BookingController controller = new BookingController(service);
```

- **Setter Injection** : Supplies dependencies through a setter method *after* construction; suitable for optional or reconfigurable dependencies, but exposes a public setter.
```java
public class BookingController {
    private BookingService service;

    public void setService(BookingService service) {
        this.service = service;
    }
}

// Manual injection
BookingService service = new BookingService();
BookingController controller = new BookingController();
controller.setService(service);
```

- **Field Injection (Spring Framework)** : A framework assigns the dependency directly into a field; concise for quick demos, but hides dependencies and makes isolated unit testing less convenient.
```java
@Controller
public class BookingController {
    @Autowired
    private BookingService service;
}
```

<br />

## 4.0 - IoC, Spring IoC Container & Spring Beans

### 4.1 - Inversion of Control (IoC)

- **IoC vs. DI** : **IoC** transfers control of object creation and lifecycle management from application code to a container (*who controls creation?*), while **DI** is the mechanism Spring uses to implement IoC (*how does an object obtain dependencies?*).
- **`ApplicationContext`** : Represents the Spring IoC Container; `SpringApplication.run(...)` starts it, reads bean definitions, resolves dependencies, and injects them automatically.
```java
@SpringBootApplication
public class DependencyInjectionApplication {
    public static void main(String[] args) {
        ApplicationContext context =
            SpringApplication.run(DependencyInjectionApplication.class, args);
    }
}
```

- **Component Scanning** : `@SpringBootApplication` scans the root package (`my.utm.di`) and all subpackages (`config/`, `controller/`, `service/`, `repository/`) automatically.

<br />

### 4.2 - Spring Beans vs. Plain Objects (POJOs)

- **Spring Bean** : Managed components (`@Controller`, `@Service`, `@Repository`) are singleton beans created by the IoC Container.
    - `@Component` : General-purpose Spring-managed component.
    - `@Controller` : Handles Spring Web MVC requests and returns view names.
    - `@Service` : Business or application logic layer.
    - `@Repository` : Data access layer.
    - `@RestController` : Web requests producing response bodies directly (JSON/text).
```java
// Spring Bean (managed singleton in ApplicationContext)
@Service
public class BookingSlotService { ... }
```


- **POJO** : Ordinary domain models and collections (`BookingSlot`, `ArrayList`) are created with `new` and must not be registered as beans.
```java
// Plain Java Object / POJO (created per request or operation)
BookingSlot slot = new BookingSlot(1, "Available");
List<BookingSlot> slots = new ArrayList<>();
```

<br />

### 4.3 - Explicit Bean Registration (`@Configuration` & `@Bean`)

- **`@Configuration`** : Placed on a configuration class to tell Spring it contains bean factory methods.
- **`@Bean`** : Placed on a method inside `@Configuration`; Spring invokes the method at startup and registers the returned object into the IoC Container.
- **When to Use It**:
  - **External library classes**: Classes from third-party JARs (such as `RestTemplate` or `ObjectMapper`) cannot be edited to add `@Service` or `@Component`.
  - **Custom initialization**: Classes that require constructor arguments or setup logic before registration (such as `new BookingGreetingHelper("SCSE 3203")`).
- **Rule**: Use **either** `@Service` (component scanning) **or** `@Bean` (Java configuration)—never annotate the same class with both.
```java
@Configuration
public class AppConfig {
    // 1. Register a plain class or external library object explicitly as a Spring Bean.
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}

@Service
public class BookingService {
    private final RestTemplate restTemplate;

    // 2. Consumers inject the @Bean-registered object via constructor like any other bean.
    public BookingService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
}
```

- **Why Not `new` Inside Consumers?** : Writing `private final RestTemplate restTemplate = new RestTemplate();` inside a controller or service reverts to the traditional approach and increases tight coupling; registering it via `@Bean` lets Spring manage a single shared instance and inject it through constructors like any `@Service`.
```java
@Service
public class BookingService {
    // Avoid: tightly coupled to a manually created instance (traditional approach).
    // private final RestTemplate restTemplate = new RestTemplate();

    // Preferred: let Spring inject the @Bean-managed instance via constructor.
    private final RestTemplate restTemplate;

    public BookingService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
}
```

<br />

## 5.0 - Wiring Dependencies & Resolving Conflicts

### 5.1 - Understanding `@Autowired` (Constructor, Setter & Field)

- `@Autowired` identifies an injection point that Spring resolves automatically (identifies required type → finds matching registered bean → supplies dependency). 
- It can be used on **constructors**, **setters**, and **fields**, though DI does not always require `@Autowired`.

1. **Constructor Injection (`@Autowired` on Constructor — Recommended)** :
   - **Why not just field injection?** : Field and setter injection only fill the dependency *after* the constructor finishes executing; if you need the service *inside* the constructor, it would still be `null`. Constructor injection also supports `private final` fields.
   - **Single constructor** : `@Autowired` is **optional** (omitting it is standard practice; keeping it does not cause an error).
   - **Multiple constructors** : `@Autowired` is **mandatory** on **exactly one** constructor so Spring knows which one to invoke; putting `@Autowired` on zero or more than one constructor causes an error.
```java
@Controller
public class BookingController {
    private final BookingService service;

    // Single constructor: @Autowired can be omitted (or placed without error).
    public BookingController(BookingService service) {
        this.service = service;
    }

    // Multiple constructors: @Autowired is mandatory on exactly ONE constructor.
    // @Autowired
    // public BookingController(BookingService service, NotificationService notification) { ... }
}
```

2. **Setter Injection (`@Autowired` on Setter Method)** :
   - Spring invokes the annotated setter automatically *after* construction.
   - Similar to field injection in timing, but exposes a public setter method to outside callers (useful for optional or reconfigurable dependencies).
```java
@Controller
public class BookingController {
    private BookingService service;

    @Autowired
    public void setService(BookingService service) {
        this.service = service;
    }
}
```

3. **Field Injection (`@Autowired` on Field)** :
   - Spring assigns the private field directly *after* construction, even when no constructor receives the dependency.
   - **Caution** : If you forget `@Autowired` while there is no constructor receiving `service`, the field remains `null`.
```java
@Controller
public class BookingController {
    @Autowired
    private BookingService service; // Remains null if @Autowired is forgotten and no constructor injects it.
}
```

<br />

### 5.2 - Ambiguity Resolution (`@Primary`, `@Qualifier` & Bean Naming)

- **`@Primary`** : Marks the default candidate when multiple beans implement the same interface (`NotificationService`).
- **`@Qualifier("beanName")`** : Explicitly selects a specific bean at the injection point, overriding `@Primary`.
- **Spring Bean Naming Rules** :
  - **First Letter Uppercase** : Spring lowercases the first letter by default (`EmailNotificationService` → `"emailNotificationService"`).
  - **First Letter Lowercase** : Keeps the lowercase name as-is (`emailNotification` → `"emailNotification"`).
  - **First Two Letters Uppercase** : Keeps the original casing unchanged instead of lowercasing the first letter (`VIPBookingService` → `"VIPBookingService"`, not `"vIPBookingService"`).
  - **Explicit Custom Name** : Specify the bean name directly in the annotation (`@Service("smsNotification")` → `"smsNotification"`).
```java
@Primary
@Service // Default bean name: "emailNotification"
public class EmailNotification implements NotificationService { ... }

@Service("smsNotification") // Explicit bean name
public class SmsNotification implements NotificationService { ... }

@Service
public class BookingService {
    public BookingService(
        @Qualifier("smsNotification") NotificationService notification
    ) { ... }
}
```

<br />

### 5.3 - Common DI Problems

- **No matching bean** : Missing `@Service`/`@Repository`/`@Bean`, or the class is outside the `@SpringBootApplication` scan package.
- **Multiple matching beans** : Two or more beans implement the same type without `@Primary` or `@Qualifier`.
- **Circular dependencies** : Component A depends on B while B depends on A; refactor responsibilities to break the cycle.

<br />

## 6.0 - Layered Architecture, CBS Request Flow & Best Practices

For singleton beans, Spring performs dependency wiring **once at startup**, not on every HTTP request:

```text
Startup Wiring (Once at Initialization):
  BookingSlotRepository ──► BookingSlotService ──► BookingSlotController

Request Flow (GET /slots):
  Browser ──► BookingSlotController ──► BookingSlotService ──► BookingSlotRepository
                     │
                     ▼
              Model ("slots") ──► templates/booking-slots.html (Displays IDs 1 and 3)
```

### Core Best Practices

1. **Prefer Constructor Injection**: Use `private final` fields for required dependencies.
2. **Keep Controllers Stateless**: Never store request-specific mutable state in singleton bean fields.
3. **Avoid `new` on Managed Services**: Never instantiate `@Service` or `@Repository` objects manually inside controllers.
4. **Not Every Object Is a Bean**: Keep domain models (`BookingSlot`) and collections (`ArrayList`) as plain POJOs.

<br />

## 7.0 - Quickstart & Verification

Run the application from `02_dependency_injection/`:

```bash
# On Linux / macOS
./mvnw spring-boot:run

# On Windows PowerShell / Command Prompt
.\mvnw.cmd spring-boot:run
```

Open [http://localhost:8080/slots](http://localhost:8080/slots) in your browser, or run the automated tests ([DependencyInjectionApplicationTests.java](file:///e:/Github/njwongzhe/01%20-%20Backend/Java/02%20-%20Advanced%20Java/01%20-%20Spring%20%26%20Thymeleaf/02_dependency_injection/src/test/java/my/utm/di/DependencyInjectionApplicationTests.java)):

```bash
.\mvnw.cmd test
```
