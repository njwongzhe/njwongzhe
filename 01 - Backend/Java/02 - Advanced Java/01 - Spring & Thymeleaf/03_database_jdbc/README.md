# Database Persistence & JDBC (`03_database_jdbc`)

<br />

## 1.0 - Project Overview & Structure

This project is a simple, easy-to-read **JDBC** and **Spring Boot `DataSource`** reference using the Campus Booking System (**CBS**) `slots` table as an example. It follows a clear learning path:

> **What is JDBC → Environment → Database Connection (Manual & Auto) → Execution (Normal & Safe) → Retrieve**

```text
03_database_jdbc/
├── pom.xml                                        # Spring Boot JDBC starter + MySQL Connector/J.
├── mvnw / mvnw.cmd                                # Maven Wrapper scripts.
└── src/
    ├── main/
    │   ├── java/my/utm/jdbc/
    │   │   ├── DatabaseJdbcApplication.java       # @SpringBootApplication entry point.
    │   │   ├── model/Slot.java                    # Domain object representing one row in slots.
    │   │   ├── connection/
    │   │   │   ├── C01_ManualConnectionDemo.java  # Manual connection via DriverManager.
    │   │   │   └── C02_AutoDataSourceCheck.java   # Auto-configured DataSource (HikariCP).
    │   │   ├── execution/
    │   │   │   ├── E01_StatementExecutionDemo.java# Normal Statement execution.
    │   │   │   └── E02_PreparedStatementDemo.java # Safe PreparedStatement (prevents SQL injection).
    │   │   └── retrieve/
    │   │       ├── R01_ResultSetDemo.java         # ResultSet iteration and mapping to List<Slot>.
    │   │       ├── SlotRepository.java            # Repository interface contract.
    │   │       └── JdbcSlotRepository.java        # Complete @Repository using DataSource + JDBC.
    │   └── resources/
    │       ├── application.properties             # MySQL DataSource settings (${CBS_DB_PASSWORD}).
    │       └── sql/cbs_setup.sql                  # CREATE DATABASE, TABLE, and sample rows (101-103).
    └── test/
        └── java/my/utm/jdbc/
            └── DatabaseJdbcApplicationTests.java  # Lightweight unit test (no live MySQL needed).
```

<br />

## 2.0 - What Is JDBC?

### 2.1 - Why Persistence Matters

- In-memory Java collections (`ArrayList`) disappear when the application restarts.
- **Data persistence** stores data beyond the lifetime of the running process.
- Common storage options:
  - **File-based**: CSV, JSON, XML
  - **Relational (chosen for CBS)**: MySQL, PostgreSQL (tables, primary/foreign keys, constraints, transactions)
  - **NoSQL**: Document (MongoDB), Key-value (Redis), Graph (Neo4j)

<br />

### 2.2 - JDBC API vs. JDBC Driver

- **JDBC (Java Database Connectivity)** is a standard Java API (`java.sql`, `javax.sql`) for accessing relational databases. It is part of Java, **not** specific to Spring and **not** an ORM framework.

| Component | Provided By | Responsibility | Examples |
| :--- | :--- | :--- | :--- |
| **JDBC API** | Java platform | Standard interfaces and classes used by your code | `Connection`, `Statement`, `PreparedStatement`, `ResultSet` |
| **JDBC Driver** | Driver vendor | Database-specific implementation and network protocol | `MySQL Connector/J`, PostgreSQL JDBC Driver |

```text
Java App ──► JDBC API ──► DriverManager / DataSource ──► MySQL Connector/J ──► MySQL Server (cbs_db)
```

<br />

### 2.3 - Main JDBC API Components

| Component | Responsibility | Common Methods |
| :--- | :--- | :--- |
| `DriverManager` | Locate driver and open a connection | `getConnection(url, user, password)` |
| `DataSource` | Preferred connection factory (supports pooling) | `getConnection()` |
| `Connection` | Active database session | `createStatement()`, `prepareStatement(sql)` |
| `Statement` | Execute fixed SQL statements | `executeQuery(sql)`, `executeUpdate(sql)`, `execute(sql)` |
| `PreparedStatement` | Execute SQL with bound `?` parameters | `setString()`, `setLong()`, `setTimestamp()`, `executeQuery()`, `executeUpdate()` |
| `ResultSet` | Read rows returned by `SELECT` | `next()`, `getLong()`, `getString()`, `getTimestamp()` |
| `SQLException` | Represent database errors | `getMessage()` |

<br />

## 3.0 - Environment Setup

### 3.1 - Prepare the MySQL Database

Run [cbs_setup.sql](./src/main/resources/sql/cbs_setup.sql) in MySQL Server to create `cbs_db`, the `slots` table, and sample rows (`101`–`103`):

```sql
CREATE DATABASE IF NOT EXISTS cbs_db;
USE cbs_db;

CREATE TABLE IF NOT EXISTS slots (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    service VARCHAR(100) NOT NULL,
    location VARCHAR(100) NOT NULL,
    starts_at DATETIME NOT NULL
);
```

<br />

### 3.2 - Add Maven Dependencies (`pom.xml`)

- `spring-boot-starter-jdbc`: Provides Spring JDBC infrastructure and **HikariCP** connection pooling.
- `mysql-connector-j`: Provides the MySQL JDBC driver (`runtime` scope).

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-jdbc</artifactId>
</dependency>

<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

<br />

### 3.3 - Set the Database Password Outside Source Code

Never hardcode real passwords in Java files or `application.properties`. Set the `CBS_DB_PASSWORD` environment variable before running:

```bash
# Windows PowerShell
$env:CBS_DB_PASSWORD="your_password"

# Linux / macOS
export CBS_DB_PASSWORD="your_password"
```

<br />

## 4.0 - Database Connection (Manual & Auto)

### 4.1 - Manual Connection (`DriverManager`)

- **Key Method**: `DriverManager.getConnection(url, username, password)` locates the driver and opens a new **physical** connection.
- **JDBC URL Format**: `jdbc:mysql://localhost:3306/cbs_db` (`host` : `port` / `database`).
- **Resource Safety**: Always wrap `Connection` in `try-with-resources` so it closes automatically even when an exception occurs.

```java
String url = "jdbc:mysql://localhost:3306/cbs_db";
String user = "cbs_user";
String password = System.getenv("CBS_DB_PASSWORD");

try (Connection conn = DriverManager.getConnection(url, user, password)) {
    System.out.println("Database connected: " + conn.getCatalog());
} catch (SQLException e) {
    System.out.println("Connection failed: " + e.getMessage());
}
```

Full code: [C01_ManualConnectionDemo.java](./src/main/java/my/utm/jdbc/connection/C01_ManualConnectionDemo.java)

<br />

### 4.2 - Auto Connection (Spring Boot `DataSource` & HikariCP)

- **Configuration (`application.properties`)**: With the JDBC starter, driver, and these 3 properties, Spring Boot automatically creates a pooled `DataSource` bean (**HikariCP**). No manual `Class.forName()` is needed.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/cbs_db
spring.datasource.username=cbs_user
spring.datasource.password=${CBS_DB_PASSWORD}
```

- **Key Difference (`DriverManager` vs. Pooled `DataSource`)**:
  - `DriverManager.getConnection(...)`: `close()` closes the physical connection every time.
  - `dataSource.getConnection()`: Borrows a reusable connection from HikariCP; `close()` **returns it to the pool**.
- **Injection & Test**: Inject `DataSource` via constructor and call `getConnection()`.

```java
@Component
public class C02_AutoDataSourceCheck implements CommandLineRunner {
    private final DataSource dataSource;

    public C02_AutoDataSourceCheck(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) throws Exception {
        try (Connection conn = dataSource.getConnection()) {
            System.out.println("Spring Boot DataSource connected: " + conn.getCatalog());
        }
    }
}
```

Full code: [C02_AutoDataSourceCheck.java](./src/main/java/my/utm/jdbc/connection/C02_AutoDataSourceCheck.java)

<br />

## 5.0 - Execution (`Statement` vs. `PreparedStatement`)

### 5.1 - Normal Execution (`Statement`)

Use `Statement` **only for fixed SQL strings** that contain no user input:

- `conn.createStatement()`: Creates a `Statement` object.
- `executeQuery(sql)`: Used for `SELECT`; returns a `ResultSet`.
- `executeUpdate(sql)`: Used for `INSERT`, `UPDATE`, `DELETE`; returns an `int` (affected row count).
- `execute(sql)`: General method; returns `true` if the first result is a `ResultSet`.

```java
try (Statement stmt = conn.createStatement()) {
    // 1. SELECT -> returns ResultSet
    ResultSet rs = stmt.executeQuery("SELECT id, service FROM slots");

    // 2. UPDATE / INSERT / DELETE -> returns affected row count
    int rows = stmt.executeUpdate("UPDATE slots SET location = 'Lab B' WHERE id = 101");

    // 3. General execution -> returns true if result is a ResultSet
    boolean hasResultSet = stmt.execute("SELECT COUNT(*) FROM slots");
}
```

Full code: [E01_StatementExecutionDemo.java](./src/main/java/my/utm/jdbc/execution/E01_StatementExecutionDemo.java)

<br />

### 5.2 - Safe Execution (`PreparedStatement` — Prevents SQL Injection)

- **SQL Injection Risk**: Concatenating untrusted user input directly into SQL lets the input change the SQL meaning (e.g., `' OR '1'='1`).
- **Parameterized Query**: Put `?` placeholders in the SQL structure first, then bind values separately so they are treated as **data, not SQL syntax**.
  - `conn.prepareStatement(sql)`: Prepares the parameterized SQL.
  - `setString(index, value)` / `setLong(...)` / `setTimestamp(...)`: Binds values (**indexes start at `1`**).
  - `executeQuery()` / `executeUpdate()`: Call **without** passing the SQL string again.
  - Note: `?` placeholders work only for **data values**, not table names, column names, or SQL keywords.

```java
// Unsafe (DO NOT DO THIS)
String badSql = "SELECT * FROM slots WHERE location = '" + location + "'";

// Safe (Parameterized Query)
String sql = "SELECT id, service FROM slots WHERE location = ?";
try (PreparedStatement stmt = conn.prepareStatement(sql)) {
    stmt.setString(1, location); // Index starts at 1.
    try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
            System.out.println(rs.getLong("id") + " " + rs.getString("service"));
        }
    }
}
```

```java
// INSERT with multiple parameters
String insertSql = "INSERT INTO slots (service, location, starts_at) VALUES (?, ?, ?)";
try (PreparedStatement stmt = conn.prepareStatement(insertSql)) {
    stmt.setString(1, service);
    stmt.setString(2, location);
    stmt.setTimestamp(3, Timestamp.valueOf(startsAt));
    int rows = stmt.executeUpdate();
}
```

Full code: [E02_PreparedStatementDemo.java](./src/main/java/my/utm/jdbc/execution/E02_PreparedStatementDemo.java)

<br />

## 6.0 - Retrieve (`ResultSet` & Object Mapping)

### 6.1 - Key `ResultSet` Methods

- `rs.next()`: Moves the cursor to the next row; returns `false` when no rows remain.
- `rs.getLong("column")`: Reads a `BIGINT` / integer column.
- `rs.getString("column")`: Reads a `VARCHAR` / text column.
- `rs.getTimestamp("column").toLocalDateTime()`: Reads a `DATETIME` column as Java `LocalDateTime`.

### 6.2 - Mapping Rows to `List<Slot>`

```java
List<Slot> slots = new ArrayList<>();
String sql = "SELECT id, service, location, starts_at FROM slots ORDER BY starts_at ASC";

try (Connection conn = dataSource.getConnection();
     Statement stmt = conn.createStatement();
     ResultSet rs = stmt.executeQuery(sql)) {

    while (rs.next()) {
        Slot slot = new Slot(
            rs.getLong("id"),
            rs.getString("service"),
            rs.getString("location"),
            rs.getTimestamp("starts_at").toLocalDateTime()
        );
        slots.add(slot);
    }
}
```

- Resources declared in `try-with-resources` close automatically in **reverse order**: `ResultSet` → `Statement` → `Connection`.
- The returned `List<Slot>` contains independent Java objects and remains usable after `ResultSet` closes.

Full code: [R01_ResultSetDemo.java](./src/main/java/my/utm/jdbc/retrieve/R01_ResultSetDemo.java)

<br />

### 6.3 - Repository Integration

By defining a [SlotRepository.java](./src/main/java/my/utm/jdbc/retrieve/SlotRepository.java) interface and implementing it in [JdbcSlotRepository.java](./src/main/java/my/utm/jdbc/retrieve/JdbcSlotRepository.java), services depend only on `List<Slot>` and stay decoupled from SQL and JDBC details.

<br />

## 7.0 - Quickstart & Verification

Run the unit test (does not require a live MySQL server):

```bash
.\mvnw.cmd test
```

Run the Spring Boot `DataSource` check (requires MySQL running with `cbs_db` and `CBS_DB_PASSWORD` set):

```bash
.\mvnw.cmd spring-boot:run
```
