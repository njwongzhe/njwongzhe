-- Database Creation and Selection
-- Create the CBS database if it does not already exist.
CREATE DATABASE IF NOT EXISTS cbs_db;
USE cbs_db;

-- Slots Table Definition
-- Store persistent service slot records for the Campus Booking System.
CREATE TABLE IF NOT EXISTS slots (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    service VARCHAR(100) NOT NULL,
    location VARCHAR(100) NOT NULL,
    starts_at DATETIME NOT NULL
);

-- Seed Sample Records
-- Insert sample slots with IDs 101 to 103 for the worked examples.
INSERT INTO slots (id, service, location, starts_at) VALUES
    (101, 'Java Clinic', 'Lab A', '2026-12-26 10:00:00'),
    (102, 'Project Clinic', 'Lab B', '2026-12-27 11:00:00'),
    (103, 'Design Clinic', 'Lab A', '2026-12-28 09:00:00');
