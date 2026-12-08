CREATE DATABASE IF NOT EXISTS academic_erp;
USE academic_erp;

DROP TABLE IF EXISTS Placement_Student;
DROP TABLE IF EXISTS Placement_Filter;
DROP TABLE IF EXISTS Student_Courses;
DROP TABLE IF EXISTS Students;
DROP TABLE IF EXISTS Placement;
DROP TABLE IF EXISTS Organisations;
DROP TABLE IF EXISTS Grades;
DROP TABLE IF EXISTS Courses;
DROP TABLE IF EXISTS Specialisation;
DROP TABLE IF EXISTS Domains;

CREATE TABLE Domains (
    domain_id INT AUTO_INCREMENT PRIMARY KEY,
    program VARCHAR(100) NOT NULL,
    batch VARCHAR(20) NOT NULL,
    capacity INT NOT NULL,
    qualification VARCHAR(100)
);

CREATE TABLE Specialisation (
    specialisation_id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    year INT,
    credits_required INT
);

CREATE TABLE Students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    roll_number VARCHAR(30) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    email VARCHAR(150) NOT NULL,
    photograph_path VARCHAR(255),
    cgpa DECIMAL(4, 2) DEFAULT 0.00,
    total_credits INT DEFAULT 0,
    graduation_year INT,
    domain INT,
    specialisation INT,
    placement_id INT
);

CREATE TABLE Courses (
    course_id INT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(30) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    year INT,
    term VARCHAR(50),
    faculty VARCHAR(150),
    credits INT NOT NULL,
    capacity INT
);

CREATE TABLE Grades (
    grade_id INT AUTO_INCREMENT PRIMARY KEY,
    letter_grade VARCHAR(10) NOT NULL,
    grade_points DECIMAL(4, 2) NOT NULL,
    comment VARCHAR(255)
);

CREATE TABLE Student_Courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    grade_id INT,
    comments VARCHAR(255)
);

CREATE TABLE Organisations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    address VARCHAR(255)
);

CREATE TABLE Placement (
    id INT AUTO_INCREMENT PRIMARY KEY,
    organisation INT NOT NULL,
    profile VARCHAR(150) NOT NULL,
    description TEXT,
    intake INT NOT NULL,
    minimum_grade DECIMAL(4, 2) NOT NULL
);

CREATE TABLE Placement_Filter (
    id INT AUTO_INCREMENT PRIMARY KEY,
    placement_id INT NOT NULL,
    specialisation INT,
    domain INT
);

CREATE TABLE Placement_Student (
    id INT AUTO_INCREMENT PRIMARY KEY,
    placement_id INT NOT NULL,
    student_id INT NOT NULL,
    cv_application VARCHAR(500) NOT NULL,
    about TEXT,
    acceptance VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    comments TEXT,
    date DATE NOT NULL
);
