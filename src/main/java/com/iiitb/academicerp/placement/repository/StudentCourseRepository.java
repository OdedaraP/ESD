package com.iiitb.academicerp.placement.repository;

import com.iiitb.academicerp.placement.entity.StudentCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentCourseRepository extends JpaRepository<StudentCourse, Integer> {

    @Query("""
        SELECT sc FROM StudentCourse sc
        JOIN FETCH sc.course
        LEFT JOIN FETCH sc.grade
        WHERE sc.student.studentId = :studentId
        ORDER BY sc.course.courseCode ASC
        """)
    List<StudentCourse> findCoursesWithGradesByStudentId(@Param("studentId") Integer studentId);
}
