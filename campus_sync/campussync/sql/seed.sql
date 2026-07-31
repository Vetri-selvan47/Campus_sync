-- ============================================================
--  CampusSync Seed Data
--  Run after schema.sql
-- ============================================================
USE campussync;

-- DEPARTMENTS
INSERT INTO departments (dept_name, dept_code) VALUES
('Computer Science & Engineering', 'CSE'),
('Electronics & Communication',    'ECE'),
('Mechanical Engineering',         'MECH'),
('Information Technology',         'IT')
ON DUPLICATE KEY UPDATE dept_name = VALUES(dept_name);

-- FACULTY  (password_hash = BCrypt of "faculty@123")
INSERT INTO faculty (faculty_code, name, designation, dept_id, email, phone, password_hash) VALUES
('FAC-CSE-2019-047', 'Dr. Ramesh Kumar',   'Associate Professor', 1, 'ramesh.k@campussync.edu',  '9800000001', '$2a$12$XF4.yJI1mwVh5nRfBkh7BOqJkFl5Xj8lm9KXzN4Q2Zw3eU6oV1W3m'),
('FAC-CSE-2020-012', 'Dr. Priya Nair',     'Assistant Professor', 1, 'priya.n@campussync.edu',   '9800000002', '$2a$12$XF4.yJI1mwVh5nRfBkh7BOqJkFl5Xj8lm9KXzN4Q2Zw3eU6oV1W3m'),
('FAC-ECE-2018-005', 'Dr. Suresh Babu',    'Professor',           2, 'suresh.b@campussync.edu',  '9800000003', '$2a$12$XF4.yJI1mwVh5nRfBkh7BOqJkFl5Xj8lm9KXzN4Q2Zw3eU6oV1W3m')
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- STUDENTS
INSERT INTO students (reg_number, name, father_name, email, phone, section, year, batch, dept_id, cgpa) VALUES
('9123128001', 'Arun Kumar',      'Kumar Selvam',   'arun.k@student.edu',    '9876543210', 'A', 3, '2023-27', 1, 8.70),
('9123128002', 'Brinda Ravi',     'Ravi Shankar',   'brinda.r@student.edu',  '9876543211', 'A', 3, '2023-27', 1, 9.10),
('9123128003', 'Chakravarthy S',  'Subramaniam P',  'chakra.s@student.edu',  '9876543212', 'A', 3, '2023-27', 1, 7.40),
('9123128004', 'Divya Priya',     'Priya Rajan',    'divya.p@student.edu',   '9876543213', 'A', 3, '2023-27', 1, 8.20),
('9123128005', 'Eswaran K',       'Karunanithi',    'eswaran.k@student.edu', '9876543214', 'A', 3, '2023-27', 1, 6.80),
('9123128006', 'Fatima Banu',     'Mohammed Ali',   'fatima.b@student.edu',  '9876543215', 'A', 3, '2023-27', 1, 7.90),
('9123128007', 'Gowtham R',       'Ramesh S',       'gowtham.r@student.edu', '9876543216', 'B', 3, '2023-27', 1, 8.50),
('9123128008', 'Harini S',        'Srinivasan P',   'harini.s@student.edu',  '9876543217', 'B', 3, '2023-27', 1, 9.30),
('9123128044', 'Priya Kumari',    'Kumaran R',      'priya.k@student.edu',   '9876543218', 'A', 3, '2023-27', 1, 6.10),
('9123128052', 'Siva Rajan',      'Rajan M',        'siva.r@student.edu',    '9876543219', 'B', 3, '2023-27', 1, 6.50)
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- SUBJECTS
INSERT INTO subjects (subject_code, subject_name, dept_id, year, credits, is_lab) VALUES
('CS301',  'Data Structures',            1, 3, 4, 0),
('CS302',  'Database Management Systems',1, 3, 4, 0),
('CS303L', 'Operating Systems Lab',      1, 3, 2, 1),
('CS304',  'Theory of Computation',      1, 3, 3, 0)
ON DUPLICATE KEY UPDATE subject_name = VALUES(subject_name);

-- FACULTY-SUBJECT MAPPING
INSERT INTO faculty_subjects (faculty_id, subject_id, section, academic_year) VALUES
(1, 1, 'A', '2025-26'),
(1, 2, 'B', '2025-26'),
(1, 3, 'A', '2025-26'),
(1, 4, 'A', '2025-26')
ON DUPLICATE KEY UPDATE section = VALUES(section);

-- SAMPLE ATTENDANCE (last 5 dates)
INSERT INTO attendance (student_id, subject_id, faculty_id, att_date, period_no, status) VALUES
(1,1,1,'2026-03-15',1,'P'),(2,1,1,'2026-03-15',1,'P'),(3,1,1,'2026-03-15',1,'A'),
(4,1,1,'2026-03-15',1,'P'),(5,1,1,'2026-03-15',1,'P'),(6,1,1,'2026-03-15',1,'P'),
(1,2,1,'2026-03-15',2,'P'),(2,2,1,'2026-03-15',2,'P'),(3,2,1,'2026-03-15',2,'P'),
(1,1,1,'2026-03-17',1,'P'),(2,1,1,'2026-03-17',1,'P'),(3,1,1,'2026-03-17',1,'P'),
(4,1,1,'2026-03-17',1,'A'),(5,1,1,'2026-03-17',1,'P'),(9,1,1,'2026-03-17',1,'A')
ON DUPLICATE KEY UPDATE status = VALUES(status);

-- LEAVE REQUESTS
INSERT INTO leave_requests (student_id, leave_type, from_date, to_date, no_of_days, reason, supporting_doc, status) VALUES
(1,  'Leave', '2026-03-18', '2026-03-19', 2, 'Medical leave — Fever and viral infection',           'Medical certificate attached',      'pending'),
(2,  'OD',    '2026-03-22', '2026-03-23', 2, 'National Hackathon at VIT Vellore',                  'Registration confirmation attached', 'pending'),
(3,  'Leave', '2026-03-25', '2026-03-28', 4, 'Family function — Sister wedding ceremony',           'No supporting document',            'pending'),
(4,  'OD',    '2026-03-24', '2026-03-24', 1, 'Paper presentation at IEEE Conference, Chennai',      'Acceptance letter attached',        'pending'),
(5,  'Leave', '2026-03-21', '2026-03-21', 1, 'Personal work',                                       'No supporting document',            'approved'),
(6,  'Leave', '2026-03-20', '2026-03-20', 1, 'Routine health checkup',                              'Clinic letter attached',            'rejected');

-- ANNOUNCEMENTS
INSERT INTO announcements (faculty_id, title, body, category, target_section) VALUES
(1, 'Mid-Semester Examination Schedule Released',
   'The mid-semester examination schedule for March 2026 has been published. Room allocations on the notice board by March 22nd.',
   'urgent', 'All'),
(1, 'Assignment 3 — Data Structures (Binary Trees)',
   'Assignment 3 on Binary Trees is due by March 5th, 2026. Submit via the college portal under CS301.',
   'info', 'A'),
(1, 'Campus Placement Drive — TCS',
   'TCS will conduct a campus placement drive on March 25th. Students with CGPA >= 6.5 are eligible.',
   'success', 'All'),
(1, 'Attendance Deficiency — Action Required',
   'Several students have attendance below 75%. Affected students must meet their faculty advisor before March 25th.',
   'warning', 'A');

-- TIMETABLE
INSERT INTO timetable (faculty_id, subject_id, section, day_of_week, period_no, room, academic_year) VALUES
(1,1,'A','Monday',   1,'Room 201','2025-26'),
(1,2,'B','Monday',   5,'Room 305','2025-26'),
(1,4,'A','Monday',   5,'Room 201','2025-26'),
(1,1,'A','Tuesday',  2,'Room 201','2025-26'),
(1,4,'A','Tuesday',  4,'Room 201','2025-26'),
(1,1,'A','Wednesday',2,'Room 201','2025-26'),
(1,2,'B','Wednesday',5,'Room 305','2025-26'),
(1,4,'A','Wednesday',7,'Room 201','2025-26'),
(1,1,'A','Thursday', 1,'Room 201','2025-26'),
(1,2,'B','Thursday', 4,'Room 305','2025-26'),
(1,1,'A','Friday',   1,'Room 201','2025-26'),
(1,2,'B','Friday',   2,'Room 305','2025-26'),
(1,3,'A','Friday',   5,'Lab 102', '2025-26'),
(1,3,'A','Monday',   3,'Lab 102', '2025-26'),
(1,3,'A','Wednesday',3,'Lab 102', '2025-26')
ON DUPLICATE KEY UPDATE room = VALUES(room);
