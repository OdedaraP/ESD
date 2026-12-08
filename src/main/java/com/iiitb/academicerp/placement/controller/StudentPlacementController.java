package com.iiitb.academicerp.placement.controller;

import com.iiitb.academicerp.placement.dto.ApplicationRequestDTO;
import com.iiitb.academicerp.placement.dto.ApplicationResponseDTO;
import com.iiitb.academicerp.placement.dto.PlacementOfferDTO;
import com.iiitb.academicerp.placement.dto.StudentProfileDTO;
import com.iiitb.academicerp.placement.service.PlacementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentPlacementController {

    private final PlacementService placementService;

    @GetMapping("/profile")
    public ResponseEntity<StudentProfileDTO> getProfile(Authentication authentication) {
        return ResponseEntity.ok(placementService.getStudentProfile(extractEmail(authentication)));
    }

    @GetMapping("/placements/eligible")
    public ResponseEntity<List<PlacementOfferDTO>> getEligiblePlacements(Authentication authentication) {
        return ResponseEntity.ok(placementService.getEligiblePlacementsForStudent(extractEmail(authentication)));
    }

    @PostMapping(value = "/placements/{placementId}/apply", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApplicationResponseDTO> applyToPlacement(
            @PathVariable Integer placementId,
            @Valid @ModelAttribute ApplicationRequestDTO request,
            Authentication authentication
    ) {
        ApplicationResponseDTO created = placementService.applyToPlacement(
                extractEmail(authentication),
                placementId,
                request
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/applications")
    public ResponseEntity<List<ApplicationResponseDTO>> getMyApplications(Authentication authentication) {
        return ResponseEntity.ok(placementService.getStudentApplications(extractEmail(authentication)));
    }

    @GetMapping("/applications/{applicationId}/cv")
    public ResponseEntity<Resource> downloadMyCv(
            @PathVariable Integer applicationId,
            Authentication authentication
    ) {
        PlacementService.CvDownloadPayload payload = placementService.loadCvForStudent(
                extractEmail(authentication),
                applicationId
        );
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(payload.contentType()))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(payload.filename()).build().toString()
                )
                .body(payload.resource());
    }

    private String extractEmail(Authentication authentication) {
        if (authentication.getPrincipal() instanceof OAuth2User oauth2User) {
            Object emailAttr = oauth2User.getAttribute("email");
            if (emailAttr != null) {
                return emailAttr.toString();
            }
        }
        return authentication.getName();
    }
}
