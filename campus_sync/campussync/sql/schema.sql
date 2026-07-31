-- ============================================================
--  CampusSync Database Schema
--  Database: MySQL 8.x
--  Run this file first, then seed.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS campussync CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campussync;

-- ─────────────────────────────────────────
-- DEPARTMENTS
-- ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS departments (
    dept_id       INT AUTO_INCREMENT PRIMARY KEY,
    dept_name     VARCHAR(100) NOT NULL,
    dept_code     VARCHAR(20)  NOT NULL UNIQUE,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ─────────────────────────────────────────
-- FACULTY
-- ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS faculty (
    faculty_id      INT AUTO_INCREMENT PRIMARY KEY,
    faculty_code    VARCHAR(30)  NOT NULL UNIQUE,
    name            VARCHAR(100) NOT NULL,
    designation     VARCHAR(60)  NOT NULL,
    dept_id         INT          NOT NULL,
    email           VARCHAR(100) NOT NULL UNIQUE,
    phone           VARCHAR(15),
    password_hash   VARCHAR(255) NOT NULL,
    is_active       TINYINT(1) DEFAULT 1,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (dept_id) REFERENCES departments(dept_id)
);

-- ─────────────────────────────────────────
-- STUDENTS
-- ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS students (
    student_id      INT AUTO_INCREMENT PRIMARY KEY,
    reg_number      VARCHAR(20)  NOT NULL UNIQUE,
    name            VARCHAR(100) NOT NULL,
    father_name     VARCHAR(100),
    email           VARCHAR(100) NOT NULL UNIQUE,
    phone           VARCHAR(15),
    section         VARCHAR(10)  NOT NULL,
    year            INT          NOT NULL,
    batch           VARCHAR(10)  NOT NULL,
    dept_id         INT          NOT NULL,
    cgpa            DECIMAL(4,2) DEFAULT 0.00,
    is_active       TINYINT(1)   DEFAULT 1,
    created_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (dept_id) REFERENCES departments(dept_id)
);

-- ─────────────────────────────────────────
-- SUBJECTS
-- ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS subjects (
    subject_id    INT AUTO_INCREMENT PRIMARY KEY,
    subject_code  VARCHAR(20)  NOT NULL UNIQUE,
    subject_name  VARCHAR(100) NOT NULL,
    dept_id       INT          NOT NULL,
    year          INT          NOT NULL,
    credits       INT          DEFAULT 3,
    is_lab        TINYINT(1)   DEFAULT 0,
    FOREIGN KEY (dept_id) REFERENCES departments(dept_id)
);

-- ─────────────────────────────────────────
-- FACULTY–SUBJECT MAPPING
-- ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS faculty_subjects (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    faculty_id    INT NOT NULL,
    subject_id    INT NOT NULL,
    section       VARCHAR(10) NOT NULL,
    academic_year VARCHAR(10) NOT NULL,
    UNIQUE KEY uq_fac_sub_sec (faculty_id, subject_id, section, academic_year),
    FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id),
    FOREIGN KEY (subject_id) REFERENCES subjects(subject_id)
);

-- ─────────────────────────────────────────
-- ATTENDANCE
-- ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS attendance (
    att_id        INT AUTO_INCREMENT PRIMARY KEY,
    student_id    INT         NOT NULL,
    subject_id    INT         NOT NULL,
    faculty_id    INT         NOT NULL,
    att_date      DATE        NOT NULL,
    period_no     INT         NOT NULL COMMENT '1-6',
    status        ENUM('P','A','OD','LATE') NOT NULL DEFAULT 'A',
    marked_at     TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_att (student_id, subject_id, att_date, period_no),
    FOREIGN KEY (student_id)  REFERENCES students(student_id),
    FOREIGN KEY (subject_id)  REFERENCES subjects(subject_id),
    FOREIGN KEY (faculty_id)  REFERENCES faculty(faculty_id)
);

-- ─────────────────────────────────────────
-- LEAVE REQUESTS
-- ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS leave_requests (
    leave_id        INT AUTO_INCREMENT PRIMARY KEY,
    student_id      INT         NOT NULL,
    leave_type      ENUM('Leave','OD') NOT NULL DEFAULT 'Leave',
    from_date       DATE        NOT NULL,
    to_date         DATE        NOT NULL,
    no_of_days      INT         NOT NULL,
    reason          TEXT        NOT NULL,
    supporting_doc  VARCHAR(255),
    status          ENUM('pending','approved','rejected') DEFAULT 'pending',
    reviewed_by     INT,
    reviewed_at     TIMESTAMP,
    applied_at      TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id)  REFERENCES students(student_id),
    FOREIGN KEY (reviewed_by) REFERENCES faculty(faculty_id)
);

-- ─────────────────────────────────────────
-- ANNOUNCEMENTS
-- ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS announcements (
    ann_id        INT AUTO_INCREMENT PRIMARY KEY,
    faculty_id    INT          NOT NULL,
    title         VARCHAR(200) NOT NULL,
    body          TEXT         NOT NULL,
    category      ENUM('info','urgent','success','warning') DEFAULT 'info',
    target_section VARCHAR(20) DEFAULT 'All',
    created_at    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id)
);

-- ─────────────────────────────────────────
-- TIMETABLE
-- ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS timetable (
    tt_id         INT AUTO_INCREMENT PRIMARY KEY,
    faculty_id    INT         NOT NULL,
    subject_id    INT         NOT NULL,
    section       VARCHAR(10) NOT NULL,
    day_of_week   ENUM('Monday','Tuesday','Wednesday','Thursday','Friday','Saturday') NOT NULL,
    period_no     INT         NOT NULL,
    room          VARCHAR(20),
    academic_year VARCHAR(10) NOT NULL,
    FOREIGN KEY (faculty_id)  REFERENCES faculty(faculty_id),
    FOREIGN KEY (subject_id)  REFERENCES subjects(subject_id)
);

-- ─────────────────────────────────────────
-- VIEWS (convenience)
-- ─────────────────────────────────────────
CREATE OR REPLACE VIEW v_student_attendance AS
SELECT
    s.student_id,
    s.reg_number,
    s.name        AS student_name,
    s.section,
    s.year,
    sub.subject_id,
    sub.subject_code,
    sub.subject_name,
    COUNT(a.att_id)                                       AS total_classes,
    SUM(a.status = 'P')                                   AS present_count,
    ROUND(SUM(a.status = 'P') / COUNT(a.att_id) * 100, 1) AS attendance_pct
FROM students s
JOIN attendance a    ON s.student_id = a.student_id
JOIN subjects sub    ON a.subject_id  = sub.subject_id
GROUP BY s.student_id, sub.subject_id;

CREATE OR REPLACE VIEW v_pending_approvals AS
SELECT
    lr.leave_id,
    lr.leave_type,
    lr.from_date,
    lr.to_date,
    lr.no_of_days,
    lr.reason,
    lr.supporting_doc,
    lr.status,
    lr.applied_at,
    s.student_id,
    s.name  AS student_name,
    s.reg_number,
    s.section
FROM leave_requests lr
JOIN students s ON lr.student_id = s.student_id
WHERE lr.status = 'pending';
