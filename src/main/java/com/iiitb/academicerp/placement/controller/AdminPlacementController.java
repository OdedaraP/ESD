package com.iiitb.academicerp.placement.controller;

import com.iiitb.academicerp.placement.dto.ApplicationResponseDTO;
import com.iiitb.academicerp.placement.dto.PlacementOfferDTO;
import com.iiitb.academicerp.placement.service.PlacementService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminPlacementController {

    private final PlacementService placementService;

    @GetMapping("/placements")
    public ResponseEntity<List<PlacementOfferDTO>> getAllPlacements() {
        return ResponseEntity.ok(placementService.getAllPlacementsForAdmin());
    }

    @GetMapping("/applications")
    public ResponseEntity<List<ApplicationResponseDTO>> getAllApplications() {
        return ResponseEntity.ok(placementService.getAllApplicationsForAdmin());
    }

    @GetMapping("/applications/{applicationId}/cv")
    public ResponseEntity<Resource> downloadApplicantCv(@PathVariable Integer applicationId) {
        PlacementService.CvDownloadPayload payload = placementService.loadCvForAdmin(applicationId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(payload.contentType()))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(payload.filename()).build().toString()
                )
                .body(payload.resource());
    }
}
