package com.iiitb.academicerp.placement.mapper;

import com.iiitb.academicerp.placement.dto.ApplicationResponseDTO;
import com.iiitb.academicerp.placement.dto.PlacementOfferDTO;
import com.iiitb.academicerp.placement.dto.StudentProfileDTO;
import com.iiitb.academicerp.placement.entity.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.nio.file.Paths;
import java.util.List;

@Component
public class PlacementMapper {

    public StudentProfileDTO toStudentProfileDTO(
            Student student,
            List<StudentCourse> studentCourses,
            BigDecimal computedCgpa,
            int totalCredits
    ) {
        List<StudentProfileDTO.CourseGradeItem> courseItems = studentCourses.stream()
                .map(sc -> {
                    Course c = sc.getCourse();
                    Grade g = sc.getGrade();
                    BigDecimal points = g != null ? g.getGradePoints() : null;
                    BigDecimal weighted = (points != null && c.getCredits() != null)
                            ? points.multiply(BigDecimal.valueOf(c.getCredits()))
                            : BigDecimal.ZERO;
                    return new StudentProfileDTO.CourseGradeItem(
                            c.getCourseCode(),
                            c.getName(),
                            c.getTerm(),
                            c.getCredits(),
                            g != null ? g.getLetterGrade() : "In Progress",
                            points,
                            weighted
                    );
                })
                .toList();

        String fullName = buildFullName(student.getFirstName(), student.getLastName());
        Domain domain = student.getDomain();
        Specialisation spec = student.getSpecialisation();

        return new StudentProfileDTO(
                student.getStudentId(),
                student.getRollNumber(),
                student.getFirstName(),
                student.getLastName(),
                fullName,
                student.getEmail(),
                student.getGraduationYear(),
                domain != null ? domain.getProgram() : "Unassigned",
                domain != null ? domain.getBatch() : "-",
                spec != null ? spec.getCode() : "-",
                spec != null ? spec.getName() : "Unassigned",
                computedCgpa,
                totalCredits,
                courseItems
        );
    }

    public PlacementOfferDTO toPlacementOfferDTO(
            Placement placement,
            List<PlacementFilter> filters,
            boolean applied
    ) {
        List<String> branches = filters.stream()
                .map(pf -> {
                    String dom = pf.getDomain() != null
                            ? pf.getDomain().getProgram() + " (" + pf.getDomain().getBatch() + ")"
                            : "All Domains";
                    String spec = pf.getSpecialisation() != null
                            ? pf.getSpecialisation().getCode() + " - " + pf.getSpecialisation().getName()
                            : "All Specialisations";
                    return dom + " | " + spec;
                })
                .toList();

        Organisation org = placement.getOrganisation();
        return new PlacementOfferDTO(
                placement.getId(),
                org != null ? org.getName() : "Unknown Organisation",
                org != null ? org.getAddress() : "",
                placement.getProfile(),
                placement.getDescription(),
                placement.getIntake(),
                placement.getMinimumGrade(),
                branches,
                applied
        );
    }

    public ApplicationResponseDTO toApplicationResponseDTO(
            PlacementStudent app,
            BigDecimal computedCgpa,
            int totalCredits,
            boolean forAdmin
    ) {
        Placement p = app.getPlacement();
        Organisation org = p.getOrganisation();
        Student s = app.getStudent();

        String cvPath = app.getCvApplication() != null ? app.getCvApplication().replace('\\', '/') : "";
        String cvFileName = cvPath.isBlank() ? "" : Paths.get(cvPath).getFileName().toString();
        String downloadUrl = (forAdmin ? "/api/admin/applications/" : "/api/student/applications/")
                + app.getId() + "/cv";

        return new ApplicationResponseDTO(
                app.getId(),
                p.getId(),
                org != null ? org.getName() : "Unknown Organisation",
                p.getProfile(),
                p.getMinimumGrade(),
                s.getStudentId(),
                s.getRollNumber(),
                buildFullName(s.getFirstName(), s.getLastName()),
                s.getEmail(),
                s.getDomain() != null ? s.getDomain().getProgram() : "Unassigned",
                s.getSpecialisation() != null ? s.getSpecialisation().getName() : "Unassigned",
                computedCgpa,
                totalCredits,
                cvFileName,
                cvPath,
                downloadUrl,
                app.getAbout(),
                app.getAcceptance(),
                app.getComments(),
                app.getDate()
        );
    }

    private String buildFullName(String firstName, String lastName) {
        if (lastName == null || lastName.isBlank()) {
            return firstName;
        }
        return firstName + " " + lastName;
    }
}
