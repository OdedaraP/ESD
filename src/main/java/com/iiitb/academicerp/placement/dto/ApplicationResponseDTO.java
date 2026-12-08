package com.iiitb.academicerp.placement.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ApplicationResponseDTO(
        Integer applicationId,
        Integer placementId,
        String organisationName,
        String profile,
        BigDecimal minimumGrade,
        Integer studentId,
        String rollNumber,
        String studentName,
        String studentEmail,
        String domainProgram,
        String specialisationName,
        BigDecimal computedCgpa,
        Integer totalCredits,
        String cvFileName,
        String cvFilePath,
        String cvDownloadUrl,
        String about,
        String acceptance,
        String comments,
        LocalDate appliedDate
) {}
