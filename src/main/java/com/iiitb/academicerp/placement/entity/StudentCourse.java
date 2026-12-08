package com.iiitb.academicerp.placement.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "Student_Courses",
    uniqueConstraints = @UniqueConstraint(name = "uk_student_courses_pair", columnNames = {"student_id", "course_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentCourse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "grade_id")
    private Grade grade;

    @Column(name = "comments", length = 255)
    private String comments;
}
