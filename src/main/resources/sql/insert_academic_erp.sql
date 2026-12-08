USE academic_erp;

-- 1. Domains
INSERT INTO Domains (domain_id, program, batch, capacity, qualification) VALUES
(1, 'M.Tech CSE', '2026', 150, 'B.Tech / B.E. in CS or IT'),
(2, 'M.Tech ECE', '2026', 60, 'B.Tech / B.E. in ECE or EEE'),
(3, 'iM.Tech CSE', '2026', 120, '10+2 with Mathematics');

-- 2. Specialisations
INSERT INTO Specialisation (specialisation_id, code, name, description, year, credits_required) VALUES
(1, 'AIML', 'Artificial Intelligence & Machine Learning', 'Deep Learning, NLP, Computer Vision, and Statistical ML', 2026, 20),
(2, 'SYS', 'Computer Systems & Software Engineering', 'Distributed Systems, Cloud Computing, and Enterprise Software', 2026, 20),
(3, 'DS', 'Data Science', 'Big Data Analytics, Data Engineering, and Predictive Modelling', 2026, 20),
(4, 'VLSI', 'VLSI & Embedded Systems', 'Digital IC Design, SoC Architecture, and Embedded Firmware', 2026, 20);

-- 3. Grades (4.0 scale)
INSERT INTO Grades (grade_id, letter_grade, grade_points, comment) VALUES
(1, 'A',  4.00, 'Outstanding'),
(2, 'A-', 3.70, 'Excellent'),
(3, 'B+', 3.40, 'Very Good'),
(4, 'B',  3.00, 'Good'),
(5, 'B-', 2.70, 'Above Average'),
(6, 'C',  2.00, 'Average');

-- 4. Courses (5 courses with credits)
INSERT INTO Courses (course_id, course_code, name, description, year, term, faculty, credits, capacity) VALUES
(1, 'CS511', 'Enterprise Software Development', 'Full-stack enterprise architecture with Spring Boot, React, and ORM', 2026, 'Term 1', 'Prof. Pratap', 4, 160),
(2, 'CS512', 'Design and Analysis of Algorithms', 'Advanced algorithmic paradigms, graph theory, and complexity', 2026, 'Term 1', 'Prof. Meenakshi', 4, 160),
(3, 'CS513', 'Machine Learning', 'Supervised and unsupervised learning, optimization, and neural networks', 2026, 'Term 1', 'Prof. Srinath', 4, 150),
(4, 'CS514', 'Data Modelling and Database Systems', 'Relational algebra, SQL, indexing, transactions, and NoSQL', 2026, 'Term 1', 'Prof. Raman', 4, 150),
(5, 'CS515', 'System Software and Operating Systems', 'Concurrency, Linux internals, memory management, and containers', 2026, 'Term 1', 'Prof. Thangaraju', 2, 160);

-- 5. Organisations
INSERT INTO Organisations (id, name, address) VALUES
(1, 'Google India', 'Bagmane Constellation Business Park, Outer Ring Road, Bengaluru'),
(2, 'Microsoft IDC', 'Microsoft Campus, Bellandur, Bengaluru'),
(3, 'Tower Research Capital', 'Cyber City, DLF Phase 2, Gurugram'),
(4, 'Texas Instruments', 'Bagmane Tech Park, C V Raman Nagar, Bengaluru');

-- 6. Placement Offers
-- Note: Student 1 ([YOUR_STUDENT_EMAIL]) belongs to Domain 1 (M.Tech CSE), Specialisation 1 (AIML),
-- and has a dynamically computed CGPA of 3.73 across 18 credits:
--   (4*4.00 + 4*3.70 + 4*3.40 + 4*4.00 + 2*3.40) / 18 = 67.20 / 18 = 3.73
INSERT INTO Placement (id, organisation, profile, description, intake, minimum_grade) VALUES
(1, 1, 'Software Engineer - AI/ML', 'Build large-scale ML inference services and generative AI infrastructure.', 6, 3.50),
(2, 2, 'Software Development Engineer (Cloud & AI)', 'Design resilient cloud microservices and distributed data platforms on Azure.', 10, 3.40),
(3, 1, 'Research Engineer - Applied ML', 'Work on multimodal foundation models and production search ranking.', 3, 3.70),
(4, 3, 'Quantitative Strategist', 'Develop ultra-low-latency statistical arbitrage and market-making models.', 2, 3.90),
(5, 4, 'VLSI & Embedded SoC Engineer', 'RTL design, timing closure, and firmware engineering for automotive SoCs.', 5, 3.20);

-- 7. Placement Filters
-- Offer 1: M.Tech CSE (AIML or DS) -> ELIGIBLE for Student 1 (CGPA 3.73 >= 3.50)
INSERT INTO Placement_Filter (id, placement_id, specialisation, domain) VALUES
(1, 1, 1, 1),
(2, 1, 3, 1),
-- Offer 2: M.Tech CSE (AIML or SYS) & iM.Tech CSE (SYS) -> ELIGIBLE for Student 1 (CGPA 3.73 >= 3.40)
(3, 2, 1, 1),
(4, 2, 2, 1),
(5, 2, 2, 3),
-- Offer 3: M.Tech CSE (AIML) -> ELIGIBLE for Student 1 (CGPA 3.73 >= 3.70)
(6, 3, 1, 1),
-- Offer 4: M.Tech CSE (AIML) -> INELIGIBLE for Student 1 due to CGPA (3.73 < 3.90 minimum_grade)
(7, 4, 1, 1),
-- Offer 5: M.Tech ECE (VLSI) -> INELIGIBLE for Student 1 due to Domain & Specialisation mismatch
(8, 5, 4, 2);

-- 8. Students
-- IMPORTANT: Replace [YOUR_STUDENT_EMAIL] with your actual Student Google Account email before running (or update via SQL).
INSERT INTO Students (
    student_id, roll_number, first_name, last_name, email, photograph_path,
    cgpa, total_credits, graduation_year, domain, specialisation, placement_id
) VALUES
(1, 'MT2026001', 'Pulin', 'Mori', 'pulin.mori2@gmail.com', NULL, 0.00, 0, 2028, 1, 1, NULL),
(2, 'MT2026045', 'Diya', 'Nair', 'diya.nair@iiitb.ac.in', NULL, 3.80, 6, 2028, 2, 4, NULL);

-- 9. Student_Courses
-- Student 1 ([YOUR_STUDENT_EMAIL]):
--   CS511 (4 cr) -> A  (4.00) = 16.00
--   CS512 (4 cr) -> A- (3.70) = 14.80
--   CS513 (4 cr) -> B+ (3.40) = 13.60
--   CS514 (4 cr) -> A  (4.00) = 16.00
--   CS515 (2 cr) -> B+ (3.40) =  6.80
--   Total = 67.20 / 18 credits => Computed CGPA = 3.73
INSERT INTO Student_Courses (id, student_id, course_id, grade_id, comments) VALUES
(1, 1, 1, 1, 'Completed Term 1'),
(2, 1, 2, 2, 'Completed Term 1'),
(3, 1, 3, 3, 'Completed Term 1'),
(4, 1, 4, 1, 'Completed Term 1'),
(5, 1, 5, 3, 'Completed Term 1'),
-- Student 2 (M.Tech ECE, VLSI):
(6, 2, 1, 2, 'Completed Term 1'),
(7, 2, 5, 1, 'Completed Term 1');

-- 10. Sample Placement_Student Application (so Admin Dashboard has initial application data)
INSERT INTO Placement_Student (id, placement_id, student_id, cv_application, about, acceptance, comments, date) VALUES
(1, 5, 2, 'uploads/cvs/MT2026045_offer5_Diya_Nair_CV.pdf', 'Experienced in embedded C, hardware security modules, and Linux kernel networking.', 'PENDING', 'Auto-verified snapshot | Roll: MT2026045 | Computed CGPA: 3.80 (6 credits)', CURRENT_DATE);
