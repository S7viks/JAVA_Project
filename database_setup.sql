-- Database Setup Script for Data Processing Application
-- Run this script in MySQL to set up the database

-- Create database
CREATE DATABASE IF NOT EXISTS dataprocessing;

-- Use the database
USE dataprocessing;

-- The table will be created automatically by the application
-- But you can also create it manually using the following:

CREATE TABLE IF NOT EXISTS data_entries (
    id INT AUTO_INCREMENT PRIMARY KEY,
    category VARCHAR(100) NOT NULL,
    value DOUBLE NOT NULL,
    timestamp DATETIME NOT NULL,
    description VARCHAR(255),
    INDEX idx_category (category),
    INDEX idx_timestamp (timestamp)
);

-- Verify table creation
SELECT 'Database setup complete!' AS Status;
SHOW TABLES;

