-- Job Application Tracker Database Schema

CREATE DATABASE IF NOT EXISTS job_tracker_db;
USE job_tracker_db;

CREATE TABLE IF NOT EXISTS applications (
    application_id INT AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(100) NOT NULL,
    job_title VARCHAR(100) NOT NULL,
    application_date DATE NOT NULL,
    deadline DATE,
    status ENUM('Applied', 'Assessment', 'Interview', 'Offer', 'Rejected', 'Withdrawn') DEFAULT 'Applied',
    job_link VARCHAR(255),
    notes VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS status_history (
    history_id INT AUTO_INCREMENT PRIMARY KEY,
    application_id INT NOT NULL,
    old_status VARCHAR(20),
    new_status VARCHAR(20) NOT NULL,
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (application_id) REFERENCES applications(application_id) ON DELETE CASCADE
);

-- Sample data
INSERT INTO applications (company_name, job_title, application_date, deadline, status, job_link) VALUES
('Cognizant', 'GenC Trainee', '2026-07-28', '2026-08-05', 'Applied', 'https://careers.cognizant.com'),
('L&T Technology Services', 'GET Trainee', '2026-07-20', '2026-07-25', 'Rejected', 'https://careers.ltts.com'),
('TCS', 'NQT Trainee', '2026-07-15', '2026-08-10', 'Assessment', 'https://nextstep.tcs.com');
