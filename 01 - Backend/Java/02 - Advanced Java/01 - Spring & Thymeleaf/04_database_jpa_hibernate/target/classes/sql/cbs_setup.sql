-- Database Creation and Selection
-- Reuse the CBS database created in module 03.
CREATE DATABASE IF NOT EXISTS cbs_db;
USE cbs_db;

-- Students Table Definition
-- Store student profiles referenced by booking records.
CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    matric_no VARCHAR(30) NOT NULL UNIQUE
);

-- Slots Table Definition
-- Store persistent service slot records.
CREATE TABLE IF NOT EXISTS slots (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    service VARCHAR(100) NOT NULL,
    location VARCHAR(100) NOT NULL,
    starts_at DATETIME NOT NULL
);

-- Bookings Table Definition
-- Link each booking to one student and one slot through foreign keys.
CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    slot_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    CONSTRAINT fk_bookings_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_bookings_slot FOREIGN KEY (slot_id) REFERENCES slots(id)
);

-- Seed Sample Records
-- Insert sample students and slots for local verification.
INSERT INTO students (id, name, matric_no) VALUES
    (1001, 'Ali bin Ahmad', 'A22EC0001'),
    (1002, 'Siti Nurhaliza', 'A22EC0002');

INSERT INTO slots (id, service, location, starts_at) VALUES
    (101, 'Java Clinic', 'Lab A', '2026-12-26 10:00:00'),
    (102, 'Project Clinic', 'Lab B', '2026-12-27 11:00:00'),
    (103, 'Design Clinic', 'Lab A', '2026-12-28 09:00:00');
