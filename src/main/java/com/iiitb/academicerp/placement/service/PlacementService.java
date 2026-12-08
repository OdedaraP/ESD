package com.iiitb.academicerp.placement.service;

import com.iiitb.academicerp.placement.dto.ApplicationRequestDTO;
import com.iiitb.academicerp.placement.dto.ApplicationResponseDTO;
import com.iiitb.academicerp.placement.dto.PlacementOfferDTO;
import com.iiitb.academicerp.placement.dto.StudentProfileDTO;
import com.iiitb.academicerp.placement.entity.*;
import com.iiitb.academicerp.placement.exception.ApiException;
import com.iiitb.academicerp.placement.mapper.PlacementMapper;
import com.iiitb.academicerp.placement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlacementService {

    private static final long MAX_CV_SIZE_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".pdf", ".doc", ".docx");

    private final StudentRepository studentRepository;
    private final StudentCourseRepository studentCourseRepository;
    private final PlacementRepository placementRepository;
    private final PlacementFilterRepository placementFilterRepository;
    private final PlacementStudentRepository placementStudentRepository;
    private final PlacementMapper placementMapper;

    @Value("${app.upload.cv-dir:uploads/cvs}")
    private String cvUploadDir;

    public record AcademicSummary(List<StudentCourse> courses, BigDecimal computedCgpa, int totalCredits) {}

    public record CvDownloadPayload(Resource resource, String filename, String contentType) {}

    @Transactional(readOnly = true)
    public StudentProfileDTO getStudentProfile(String email) {
        Student student = requireRegisteredStudent(email);
        AcademicSummary summary = computeAcademicSummary(student.getStudentId());
        return placementMapper.toStudentProfileDTO(
                student,
                summary.courses(),
                summary.computedCgpa(),
                summary.totalCredits()
        );
    }

    @Transactional(readOnly = true)
    public List<PlacementOfferDTO> getEligiblePlacementsForStudent(String email) {
        Student student = requireRegisteredStudent(email);
        AcademicSummary summary = computeAcademicSummary(student.getStudentId());

        List<Placement> allPlacements = placementRepository.findAllWithOrganisation();
        Map<Integer, List<PlacementFilter>> filtersByPlacement = groupFiltersByPlacementId(
                placementFilterRepository.findAllWithDetails()
        );
        Set<Integer> appliedPlacementIds = placementStudentRepository
                .findByStudentIdWithDetails(student.getStudentId())
                .stream()
                .map(ps -> ps.getPlacement().getId())
                .collect(Collectors.toSet());

        return allPlacements.stream()
                .filter(p -> evaluateIneligibilityReason(
                        student,
                        summary.computedCgpa(),
                        p,
                        filtersByPlacement.getOrDefault(p.getId(), List.of())
                ).isEmpty())
                .map(p -> placementMapper.toPlacementOfferDTO(
                        p,
                        filtersByPlacement.getOrDefault(p.getId(), List.of()),
                        appliedPlacementIds.contains(p.getId())
                ))
                .toList();
    }

    @Transactional
    public ApplicationResponseDTO applyToPlacement(
            String email,
            Integer placementId,
            ApplicationRequestDTO request
    ) {
        MultipartFile cvFile = request != null ? request.getCv() : null;
        validateCvFile(cvFile);

        Student student = requireRegisteredStudent(email);
        Placement placement = placementRepository.findById(placementId)
                .orElseThrow(() -> ApiException.notFound(
                        "Placement offer with ID " + placementId + " does not exist."
                ));

        if (placementStudentRepository.existsByPlacement_IdAndStudent_StudentId(
                placementId, student.getStudentId()
        )) {
            throw ApiException.conflict(
                    "Duplicate application: you have already applied to '"
                            + placement.getProfile() + "' at " + placement.getOrganisation().getName() + "."
            );
        }

        AcademicSummary summary = computeAcademicSummary(student.getStudentId());
        List<PlacementFilter> offerFilters = placementFilterRepository.findByPlacementIdWithDetails(placementId);
        Optional<String> ineligibilityReason = evaluateIneligibilityReason(
                student,
                summary.computedCgpa(),
                placement,
                offerFilters
        );
        if (ineligibilityReason.isPresent()) {
            throw ApiException.badRequest("Ineligible for placement offer: " + ineligibilityReason.get());
        }

        Path storedPath = storeCvOnDisk(cvFile, student.getRollNumber(), placementId);
        try {
            // Keep student's cached academic snapshot up to date alongside dynamic calculation
            student.setCgpa(summary.computedCgpa());
            student.setTotalCredits(summary.totalCredits());
            studentRepository.save(student);

            String snapshotComment = String.format(
                    "Auto-verified snapshot | Roll: %s | Computed CGPA: %s (%d credits)",
                    student.getRollNumber(),
                    summary.computedCgpa().toPlainString(),
                    summary.totalCredits()
            );

            String aboutNote = (request.getAbout() != null && !request.getAbout().isBlank())
                    ? request.getAbout().trim()
                    : null;

            PlacementStudent application = PlacementStudent.builder()
                    .placement(placement)
                    .student(student)
                    .cvApplication(storedPath.toString().replace('\\', '/'))
                    .about(aboutNote)
                    .acceptance("PENDING")
                    .comments(snapshotComment)
                    .date(LocalDate.now())
                    .build();

            PlacementStudent saved = placementStudentRepository.saveAndFlush(application);
            return placementMapper.toApplicationResponseDTO(
                    saved,
                    summary.computedCgpa(),
                    summary.totalCredits(),
                    false
            );
        } catch (RuntimeException ex) {
            deleteQuietly(storedPath);
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponseDTO> getStudentApplications(String email) {
        Student student = requireRegisteredStudent(email);
        AcademicSummary summary = computeAcademicSummary(student.getStudentId());
        return placementStudentRepository.findByStudentIdWithDetails(student.getStudentId())
                .stream()
                .map(app -> placementMapper.toApplicationResponseDTO(
                        app,
                        summary.computedCgpa(),
                        summary.totalCredits(),
                        false
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PlacementOfferDTO> getAllPlacementsForAdmin() {
        List<Placement> allPlacements = placementRepository.findAllWithOrganisation();
        Map<Integer, List<PlacementFilter>> filtersByPlacement = groupFiltersByPlacementId(
                placementFilterRepository.findAllWithDetails()
        );
        return allPlacements.stream()
                .map(p -> placementMapper.toPlacementOfferDTO(
                        p,
                        filtersByPlacement.getOrDefault(p.getId(), List.of()),
                        false
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponseDTO> getAllApplicationsForAdmin() {
        List<PlacementStudent> applications = placementStudentRepository.findAllWithDetails();
        Map<Integer, AcademicSummary> summaryCache = new HashMap<>();
        return applications.stream()
                .map(app -> {
                    Integer studentId = app.getStudent().getStudentId();
                    AcademicSummary summary = summaryCache.computeIfAbsent(studentId, this::computeAcademicSummary);
                    return placementMapper.toApplicationResponseDTO(
                            app,
                            summary.computedCgpa(),
                            summary.totalCredits(),
                            true
                    );
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public CvDownloadPayload loadCvForAdmin(Integer applicationId) {
        PlacementStudent app = placementStudentRepository.findById(applicationId)
                .orElseThrow(() -> ApiException.notFound(
                        "Application record with ID " + applicationId + " was not found."
                ));
        return resolveCvResource(app);
    }

    @Transactional(readOnly = true)
    public CvDownloadPayload loadCvForStudent(String email, Integer applicationId) {
        Student student = requireRegisteredStudent(email);
        PlacementStudent app = placementStudentRepository.findById(applicationId)
                .orElseThrow(() -> ApiException.notFound(
                        "Application record with ID " + applicationId + " was not found."
                ));
        if (!app.getStudent().getStudentId().equals(student.getStudentId())) {
            throw ApiException.forbidden("You are only permitted to access your own uploaded CV.");
        }
        return resolveCvResource(app);
    }

    public AcademicSummary computeAcademicSummary(Integer studentId) {
        List<StudentCourse> courses = studentCourseRepository.findCoursesWithGradesByStudentId(studentId);
        BigDecimal totalWeightedPoints = BigDecimal.ZERO;
        int totalCredits = 0;

        for (StudentCourse sc : courses) {
            Course course = sc.getCourse();
            Grade grade = sc.getGrade();
            if (course != null && grade != null && course.getCredits() != null && course.getCredits() > 0
                    && grade.getGradePoints() != null) {
                BigDecimal creditsBd = BigDecimal.valueOf(course.getCredits());
                totalWeightedPoints = totalWeightedPoints.add(creditsBd.multiply(grade.getGradePoints()));
                totalCredits += course.getCredits();
            }
        }

        BigDecimal computedCgpa = totalCredits > 0
                ? totalWeightedPoints.divide(BigDecimal.valueOf(totalCredits), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        return new AcademicSummary(courses, computedCgpa, totalCredits);
    }

    private Optional<String> evaluateIneligibilityReason(
            Student student,
            BigDecimal computedCgpa,
            Placement placement,
            List<PlacementFilter> filters
    ) {
        if (filters == null || filters.isEmpty()) {
            return Optional.of("No domain/specialisation eligibility filters are defined for this offer.");
        }

        Integer studentDomainId = student.getDomain() != null ? student.getDomain().getDomainId() : null;
        Integer studentSpecId = student.getSpecialisation() != null
                ? student.getSpecialisation().getSpecialisationId()
                : null;

        boolean filterMatched = filters.stream().anyMatch(pf -> {
            boolean domainOk = pf.getDomain() == null
                    || (studentDomainId != null && pf.getDomain().getDomainId().equals(studentDomainId));
            boolean specOk = pf.getSpecialisation() == null
                    || (studentSpecId != null && pf.getSpecialisation().getSpecialisationId().equals(studentSpecId));
            return domainOk && specOk;
        });

        if (!filterMatched) {
            String studentDomain = student.getDomain() != null ? student.getDomain().getProgram() : "None";
            String studentSpec = student.getSpecialisation() != null ? student.getSpecialisation().getCode() : "None";
            return Optional.of(String.format(
                    "Domain/Specialisation mismatch (your profile: %s - %s does not match offer requirements).",
                    studentDomain,
                    studentSpec
            ));
        }

        if (placement.getMinimumGrade() != null && computedCgpa.compareTo(placement.getMinimumGrade()) < 0) {
            return Optional.of(String.format(
                    "Computed CGPA (%s) is below the minimum required grade (%s).",
                    computedCgpa.toPlainString(),
                    placement.getMinimumGrade().toPlainString()
            ));
        }

        return Optional.empty();
    }

    private Student requireRegisteredStudent(String email) {
        if (email == null || email.isBlank()) {
            throw ApiException.notFound("Authenticated account does not contain a valid email address.");
        }
        return studentRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> ApiException.notFound(
                        "Unregistered student email: '" + email + "' was not found in the Students table."
                ));
    }

    private void validateCvFile(MultipartFile cvFile) {
        if (cvFile == null || cvFile.isEmpty()) {
            throw ApiException.badRequest("CV file is required and cannot be empty.");
        }
        if (cvFile.getSize() > MAX_CV_SIZE_BYTES) {
            throw ApiException.payloadTooLarge("Uploaded CV exceeds the maximum allowed file size of 5 MB.");
        }
        String originalName = cvFile.getOriginalFilename();
        if (originalName == null || originalName.isBlank()) {
            throw ApiException.badRequest("Uploaded CV must have a valid file name.");
        }
        String lower = originalName.trim().toLowerCase(Locale.ROOT);
        int dotIndex = lower.lastIndexOf('.');
        String ext = dotIndex >= 0 ? lower.substring(dotIndex) : "";
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw ApiException.badRequest(
                    "Unsupported CV file type '" + (ext.isEmpty() ? "unknown" : ext)
                            + "'. Only .pdf, .doc, and .docx files are allowed."
            );
        }
    }

    private Path storeCvOnDisk(MultipartFile cvFile, String rollNumber, Integer placementId) {
        try {
            Path uploadRoot = Paths.get(cvUploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadRoot);

            String rawFilename = Paths.get(Objects.requireNonNull(cvFile.getOriginalFilename()))
                    .getFileName()
                    .toString();
            String sanitized = rawFilename.replaceAll("[^a-zA-Z0-9._-]", "_");
            String storedFilename = rollNumber + "_offer" + placementId + "_" + System.currentTimeMillis()
                    + "_" + sanitized;

            Path targetPath = uploadRoot.resolve(storedFilename).normalize();
            if (!targetPath.startsWith(uploadRoot)) {
                throw ApiException.badRequest("Invalid CV file name.");
            }

            Files.copy(cvFile.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            // Return relative path if cvUploadDir is relative, otherwise normalized path
            Path configuredRoot = Paths.get(cvUploadDir);
            return configuredRoot.isAbsolute() ? targetPath : configuredRoot.resolve(storedFilename).normalize();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to save uploaded CV file on server.", ex);
        }
    }

    private CvDownloadPayload resolveCvResource(PlacementStudent app) {
        String stored = app.getCvApplication();
        if (stored == null || stored.isBlank()) {
            throw ApiException.notFound("No CV file path is recorded for application ID " + app.getId() + ".");
        }
        Path uploadRoot = Paths.get(cvUploadDir).toAbsolutePath().normalize();
        Path filePath = Paths.get(stored).toAbsolutePath().normalize();
        if (!filePath.startsWith(uploadRoot) || !Files.exists(filePath) || !Files.isReadable(filePath)) {
            throw ApiException.notFound("Stored CV file could not be found on the server.");
        }
        try {
            Resource resource = new UrlResource(filePath.toUri());
            String filename = filePath.getFileName().toString();
            String lower = filename.toLowerCase(Locale.ROOT);
            String contentType = lower.endsWith(".pdf")
                    ? "application/pdf"
                    : lower.endsWith(".docx")
                    ? "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                    : "application/msword";
            return new CvDownloadPayload(resource, filename, contentType);
        } catch (MalformedURLException ex) {
            throw ApiException.notFound("Invalid stored CV file URI.");
        }
    }

    private Map<Integer, List<PlacementFilter>> groupFiltersByPlacementId(List<PlacementFilter> filters) {
        return filters.stream().collect(Collectors.groupingBy(pf -> pf.getPlacement().getId()));
    }

    private void deleteQuietly(Path path) {
        if (path != null) {
            try {
                Files.deleteIfExists(path.toAbsolutePath().normalize());
            } catch (IOException ignored) {
            }
        }
    }
}
