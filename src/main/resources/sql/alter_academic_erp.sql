USE academic_erp;

-- Unique Constraints
ALTER TABLE Specialisation
    ADD CONSTRAINT uk_specialisation_code UNIQUE (code);

ALTER TABLE Students
    ADD CONSTRAINT uk_students_roll_number UNIQUE (roll_number);

ALTER TABLE Students
    ADD CONSTRAINT uk_students_email UNIQUE (email);

ALTER TABLE Courses
    ADD CONSTRAINT uk_courses_course_code UNIQUE (course_code);

ALTER TABLE Student_Courses
    ADD CONSTRAINT uk_student_courses_pair UNIQUE (student_id, course_id);

ALTER TABLE Placement_Filter
    ADD CONSTRAINT uk_placement_filter_rule UNIQUE (placement_id, specialisation, domain);

ALTER TABLE Placement_Student
    ADD CONSTRAINT uk_placement_student_application UNIQUE (placement_id, student_id);

-- Foreign Key Constraints
ALTER TABLE Students
    ADD CONSTRAINT fk_students_domain
        FOREIGN KEY (domain) REFERENCES Domains (domain_id);

ALTER TABLE Students
    ADD CONSTRAINT fk_students_specialisation
        FOREIGN KEY (specialisation) REFERENCES Specialisation (specialisation_id);

ALTER TABLE Students
    ADD CONSTRAINT fk_students_placement
        FOREIGN KEY (placement_id) REFERENCES Placement (id);

ALTER TABLE Student_Courses
    ADD CONSTRAINT fk_student_courses_student
        FOREIGN KEY (student_id) REFERENCES Students (student_id);

ALTER TABLE Student_Courses
    ADD CONSTRAINT fk_student_courses_course
        FOREIGN KEY (course_id) REFERENCES Courses (course_id);

ALTER TABLE Student_Courses
    ADD CONSTRAINT fk_student_courses_grade
        FOREIGN KEY (grade_id) REFERENCES Grades (grade_id);

ALTER TABLE Placement
    ADD CONSTRAINT fk_placement_organisation
        FOREIGN KEY (organisation) REFERENCES Organisations (id);

ALTER TABLE Placement_Filter
    ADD CONSTRAINT fk_placement_filter_placement
        FOREIGN KEY (placement_id) REFERENCES Placement (id);

ALTER TABLE Placement_Filter
    ADD CONSTRAINT fk_placement_filter_specialisation
        FOREIGN KEY (specialisation) REFERENCES Specialisation (specialisation_id);

ALTER TABLE Placement_Filter
    ADD CONSTRAINT fk_placement_filter_domain
        FOREIGN KEY (domain) REFERENCES Domains (domain_id);

ALTER TABLE Placement_Student
    ADD CONSTRAINT fk_placement_student_placement
        FOREIGN KEY (placement_id) REFERENCES Placement (id);

ALTER TABLE Placement_Student
    ADD CONSTRAINT fk_placement_student_student
        FOREIGN KEY (student_id) REFERENCES Students (student_id);
