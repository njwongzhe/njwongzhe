# JPA, Hibernate & Spring Data JPA (`04_database_jpa_hibernate`)

<br />

## 1.0 - Project Overview & Structure

This project is a simple, easy-to-read **ORM, JPA, Hibernate, and Spring Data JPA** reference built on top of the Campus Booking System (**CBS**) tables (`students`, `slots`, `bookings`). It builds directly on `03_database_jdbc` by replacing manual SQL and `ResultSet` mapping with entity mappings, repositories, and transactions.

```text
04_database_jpa_hibernate/
├── pom.xml                                       # Replaces starter-jdbc with starter-data-jpa.
├── mvnw / mvnw.cmd                               # Maven Wrapper scripts.
└── src/
    ├── main/
    │   ├── java/my/utm/jpa/
    │   │   ├── DatabaseJpaApplication.java       # @SpringBootApplication entry point.
    │   │   ├── model/
    │   │   │   ├── Student.java                  # @Entity mapped to students table.
    │   │   │   ├── Slot.java                     # @Entity, @Table, @Id, @Column, @Transient.
    │   │   │   ├── Booking.java                  # @ManyToOne, @JoinColumn, @Enumerated(STRING).
    │   │   │   ├── SlotStatus.java               # Calculated status (not persisted).
    │   │   │   └── BookingStatus.java            # Persisted status (PENDING/CONFIRMED/CANCELLED).
    │   │   ├── repository/
    │   │   │   ├── StudentRepository.java        # JpaRepository<Student, Long>.
    │   │   │   ├── SlotRepository.java           # CRUD + Derived Queries + @Query JPQL.
    │   │   │   └── BookingRepository.java        # Property traversal queries (findByStudent_Id).
    │   │   └── service/
    │   │       ├── SlotService.java              # CRUD and query service examples.
    │   │       └── BookingService.java           # @Transactional booking & cancellation flows.
    │   └── resources/
    │       ├── application.properties            # DataSource + ddl-auto + show-sql + format_sql.
    │       └── sql/cbs_setup.sql                 # students, slots, bookings tables & sample data.
    └── test/
        └── java/my/utm/jpa/
            └── DatabaseJpaApplicationTests.java  # Lightweight unit tests (no live MySQL needed).
```

<br />

## 2.0 - ORM, JPA, Hibernate & JDBC

### 2.1 - Why ORM?

- **Object-Relational Mismatch**: Java works with objects, properties, and references (`Booking` holds a `Slot` object). MySQL works with tables, columns, and foreign keys (`bookings` stores `slot_id`).
- **ORM (Object-Relational Mapping)** maps Java classes to database tables and automatically converts between objects and rows.
  - **Benefits**: Eliminates repetitive SQL and `ResultSet` mapping code.
  - **Limitations**: Does not remove the need for SQL knowledge, sound schema design, or transaction boundaries.

### 2.2 - How the Stack Works Together

```text
Spring Data JPA   ──► Simplifies repository interfaces (no boilerplate CRUD implementation)
        ▼
JPA API           ──► Standard specification & annotations (jakarta.persistence.*)
        ▼
Hibernate ORM     ──► Implementation that generates SQL & tracks entity state
        ▼
DataSource / JDBC ──► Connects to MySQL using mysql-connector-j
        ▼
MySQL Server      ──► Persistent database storage (cbs_db)
```

- **Important Distinction**: `JPA` is a **standard/API** (not an engine). `Hibernate` is the **ORM provider** implementing JPA. `Spring Data JPA` sits on top of JPA to generate repository implementations automatically.

<br />

## 3.0 - Environment Setup

### 3.1 - Replace Dependency (`pom.xml`)

Replace `spring-boot-starter-jdbc` (from `03_database_jdbc`) with `spring-boot-starter-data-jpa`, and keep `mysql-connector-j`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

### 3.2 - Configure JPA & Schema (`application.properties`)

Reuse the same `cbs_db` connection settings and add JPA properties:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/cbs_db
spring.datasource.username=cbs_user
spring.datasource.password=${CBS_DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

- `ddl-auto=validate`: Checks entity mappings against existing tables **without** modifying data. (Use `update` only on disposable dev databases.)
- `show-sql=true` & `format_sql=true`: Prints formatted SQL in the console for learning and debugging.

<br />

## 4.0 - Entity Mapping

An **entity** is a Java class whose state is managed by JPA/Hibernate and mapped to a database table.

| Annotation | Purpose | Key Note |
| :--- | :--- | :--- |
| `@Entity` | Marks the class as a persistent JPA entity | Must have a `public` or `protected` no-arg constructor |
| `@Table(name = "slots")` | Specifies the target database table name | Without `@Table`, JPA defaults to the class name (`"slot"`) |
| `@Id` | Marks the primary key field | Maps to the table's PK |
| `@GeneratedValue(strategy = GenerationType.IDENTITY)` | Delegates ID generation to the DB | Matches MySQL `AUTO_INCREMENT`; `id` is `null` before save |
| `@Column(name = "starts_at")` | Maps a field to a differently named column | Needed for `startsAt` ↔ `starts_at` |
| `@Transient` | Excludes a field from database persistence | Used for calculated values like `SlotStatus` |

```java
@Entity
@Table(name = "slots") // Without @Table, defaults to table "slot".
public class Slot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-generated by MySQL.
    private Long id;

    private String service;
    private String location;

    @Column(name = "starts_at") // Manual mapping when Java name != SQL column name.
    private LocalDateTime startsAt;

    @Transient // Not stored in the database.
    private SlotStatus status;

    protected Slot() {} // Required no-arg constructor for JPA.

    public Slot(String service, String location, LocalDateTime startsAt) {
        this.service = service;
        this.location = location;
        this.startsAt = startsAt;
    }
}
```

Full code: [Slot.java](./src/main/java/my/utm/jpa/model/Slot.java)

<br />

## 5.0 - Entity Relationships & Enum Mapping

### 5.1 - Four Relationship Types in JPA

Relationship annotations always read **from the current class → target class**:

| Annotation | Relationship | Meaning | Simple Example |
| :--- | :--- | :--- | :--- |
| `@OneToOne` | One-to-one (`1 : 1`) | One entity links to exactly one target entity | One `Student` has one `Profile` |
| `@OneToMany` | One-to-many (`1 : N`) | One entity links to a collection of target entities | One `Student` has many `Booking` records |
| `@ManyToOne` | Many-to-one (`N : 1`) | Many entities link to one target entity *(course focus)* | Many `Booking` records reference one `Student` or `Slot` |
| `@ManyToMany` | Many-to-many (`N : N`) | Many entities link to many target entities (uses a join table) | Many `Student` entities enroll in many `Course` entities |

<br />

### 5.2 - `@ManyToOne` & `@JoinColumn`

- In `Booking.java`, `@ManyToOne` means **many `Booking` rows can reference one `Student` (or `Slot`)**.
- `optional = false`: The association cannot be `null` in Java.
- `@JoinColumn(name = "student_id", nullable = false)`: Specifies the foreign key column name and adds a `NOT NULL` constraint.

<br />

### 5.3 - `@Enumerated`

- `EnumType.STRING`: Stores readable names such as `"PENDING"`, `"CONFIRMED"`, `"CANCELLED"` (**recommended**).
- `EnumType.ORDINAL`: Stores numeric positions `0`, `1`, `2` (fragile if enum order changes).

```java
@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(optional = false)
    @JoinColumn(name = "slot_id", nullable = false)
    private Slot slot;

    @Enumerated(EnumType.STRING) // Stores "CONFIRMED", not 1.
    private BookingStatus status;
}
```

Full code: [Booking.java](./src/main/java/my/utm/jpa/model/Booking.java)

<br />

## 6.0 - Spring Data JPA Repository & Queries

### 6.1 - `JpaRepository<T, ID>` & Inherited CRUD

- `T` = entity class (`Slot`)
- `ID` = primary key type (`Long`)
- Spring Data generates the implementation proxy automatically—no SQL or concrete class needed.

| Method | Operation | Return Type |
| :--- | :--- | :--- |
| `save(entity)` | `INSERT` (if new / `id == null`) or `UPDATE` (if existing) | Saved entity `T` |
| `findAll()` | Retrieve all rows | `List<T>` |
| `findById(id)` | Retrieve one row by PK | `Optional<T>` |
| `deleteById(id)` / `delete(entity)` | Delete row (check FK constraints first) | `void` |
| `existsById(id)` | Check whether a row exists | `boolean` |
| `count()` | Count total rows | `long` |

```java
public interface SlotRepository extends JpaRepository<Slot, Long> {
}
```

<br />

### 6.2 - Derived Query Methods

Spring Data JPA generates SQL directly from method names using `find` + `By` + **Java property name**:

> **Placeholders**: `<Field>`, `<A>`, and `<B>` all represent **Java entity property names** (e.g., `location` → `Location`, `startsAt` → `StartsAt`), **not** SQL column names.
>
> **Naming Trap**: Always use camelCase Java property names (`startsAt`), **not** SQL column names (`starts_at`). Avoid underscores (`_`) in Java entity field names because Spring Data JPA treats `_` as **property traversal** (e.g., `findByStudent_Id` means `booking.student.id`).

**1. Single-Condition Keywords**

| Pattern | Example Method | SQL Meaning |
| :--- | :--- | :--- |
| `findBy<Field>` | `findByLocation(String loc)` | `location = loc` |
| `findBy<Field>Containing` | `findByServiceContaining(String text)` | `service LIKE '%text%'` |
| `findBy<Field>StartingWith` | `findByServiceStartingWith(String text)` | `service LIKE 'text%'` |
| `findBy<Field>After` | `findByStartsAtAfter(LocalDateTime t)` | `startsAt > t` |
| `findBy<Field>Before` | `findByStartsAtBefore(LocalDateTime t)` | `startsAt < t` |
| `findBy<Field>Between` | `findByStartsAtBetween(a, b)` | `startsAt` between `a` and `b` |
| `findBy<Field>GreaterThanEqual` | `findByStartsAtGreaterThanEqual(LocalDateTime t)` | `startsAt >= t` |
| `findBy<Field>LessThanEqual` | `findByStartsAtLessThanEqual(LocalDateTime t)` | `startsAt <= t` |

**2. Combining Conditions & Ordering**

| Pattern | Example Method | SQL Meaning |
| :--- | :--- | :--- |
| `findBy<A>And<B>` | `findByLocationAndService(loc, svc)` | Both conditions must match (`AND`) |
| `findBy<A>Or<B>` | `findByLocationOrService(loc, svc)` | Either condition may match (`OR`) |
| `findBy<A>OrderBy<B>Asc` | `findByLocationOrderByStartsAtAsc(loc)` | Sorts ascending (`ORDER BY ... ASC`) |
| `findBy<A>OrderBy<B>Desc` | `findByLocationOrderByStartsAtDesc(loc)` | Sorts descending (`ORDER BY ... DESC`) |

```java
// Combined Conditions With Ordering
// You can mix and match single-condition keywords, And/Or, and OrderBy freely as needed.
// If a method name gets too long to read, switch to @Query (JPQL) in Section 6.3.
List<Slot> findByLocationAndStartsAtAfterOrderByStartsAtAsc(
    String location, LocalDateTime time);

// Method Name Breakdown
// findBy        -> Starts the derived query predicate.
// Location      -> Matches Slot.location == location.
// And           -> Requires both conditions to be true.
// StartsAtAfter -> Matches Slot.startsAt > time.
// OrderBy       -> Starts the sorting clause.
// StartsAtAsc   -> Sorts matching slots by Slot.startsAt from earliest to latest.
```

<br />

### 6.3 - JPQL & `@Query`

Use **JPQL** when method names get too long. JPQL queries **entity classes and Java properties** (`Slot`, `s.location`, `s.startsAt`), not SQL table or column names.

- `:loc` and `:time` are named parameters bound safely with `@Param(...)` (prevents SQL injection).
- Note: The `+` inside `@Query(...)` is only **Java string concatenation** for readability across lines, not JPQL syntax.

```java
@Query("SELECT s FROM Slot s " +
       "WHERE s.location = :loc " +
       "AND s.startsAt > :time " +
       "ORDER BY s.startsAt ASC")
List<Slot> searchUpcomingSlots(
    @Param("loc") String location,
    @Param("time") LocalDateTime time
);
```

Full code: [SlotRepository.java](./src/main/java/my/utm/jpa/repository/SlotRepository.java) & [BookingRepository.java](./src/main/java/my/utm/jpa/repository/BookingRepository.java)

<br />

### 6.4 - Choosing the Right Query Approach

| Approach | Example | When to Use |
| :--- | :--- | :--- |
| **Inherited CRUD** | `findAll()`, `findById(id)`, `save(s)`, `deleteById(id)` | Standard single-entity operations |
| **Derived Query** | `findByLocation(String location)` | Simple filters and sorting |
| **`@Query` (JPQL)** | `searchUpcomingSlots(location, time)` | Explicit or multi-condition queries |

<br />

## 7.0 - Transaction Management (`@Transactional`)

A **transaction** groups multiple database operations into one atomic unit of work:

- **Commit**: If the method completes normally, all database changes become permanent.
- **Rollback**: If an **unchecked exception** escapes at **any step**, Spring automatically reverts all previous steps in that method.
- Place `@Transactional` on `public` `@Service` methods (called through the Spring bean).
- **Important Limit**: `@Transactional` guarantees atomicity, but does **not** automatically prevent concurrent double bookings on its own.

```java
@Transactional
public Booking createSlotAndBooking(Slot slot, Student student) {
    Slot savedSlot = slots.save(slot);
    // If this second save fails with an unchecked exception, savedSlot is rolled back too.
    return bookings.save(new Booking(student, savedSlot));
}
```

Full code: [BookingService.java](./src/main/java/my/utm/jpa/service/BookingService.java)

<br />

## 8.0 - Quickstart & Verification

Run the unit tests (does not require a live MySQL server):

```bash
.\mvnw.cmd test
```

Run the Spring Boot app (requires MySQL running with [cbs_setup.sql](./src/main/resources/sql/cbs_setup.sql) applied and `CBS_DB_PASSWORD` set):

```bash
.\mvnw.cmd spring-boot:run
```

### Verification Checklist (Lab Exercise 4)

| Operation | Expected Result |
| :--- | :--- |
| Create slot | New database record with generated `id` |
| Search slots | Matching slots returned in expected order |
| Book available slot | `CONFIRMED` booking linked to `student_id` and `slot_id` |
| Book same slot again | Second sequential confirmed booking rejected |
| Cancel booking | Status updated to `CANCELLED` (history retained) |
| Restart application | All persisted records remain available |
