package com.iiitb.academicerp.placement.dto;

import java.math.BigDecimal;
import java.util.List;

public record StudentProfileDTO(
        Integer studentId,
        String rollNumber,
        String firstName,
        String lastName,
        String fullName,
        String email,
        Integer graduationYear,
        String domainProgram,
        String domainBatch,
        String specialisationCode,
        String specialisationName,
        BigDecimal computedCgpa,
        Integer totalCredits,
        List<CourseGradeItem> courses
) {
    public record CourseGradeItem(
            String courseCode,
            String courseName,
            String term,
            Integer credits,
            String letterGrade,
            BigDecimal gradePoints,
            BigDecimal weightedPoints
    ) {}
}
