-- Database Selection
-- Reuse the CBS database created in modules 03 and 04.
CREATE DATABASE IF NOT EXISTS cbs_db;
USE cbs_db;

-- User Accounts Table Definition
-- Store persistent login credentials using BCrypt password hashes and roles without the ROLE_ prefix.
CREATE TABLE IF NOT EXISTS user_accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(60) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    domain_id BIGINT NULL
);

-- Seed Sample Accounts Note
-- Generate BCrypt hashes in Java via BCryptPasswordEncoder.encode(rawPassword) before inserting rows.
-- Never store plain-text passwords in SQL scripts or database columns.
-- Example application-level seeding:
--   student01 -> role = 'STUDENT', domain_id = 1001, passwordHash = encoder.encode("student123")
--   staff01   -> role = 'STAFF',   domain_id = 900,  passwordHash = encoder.encode("staff123")
