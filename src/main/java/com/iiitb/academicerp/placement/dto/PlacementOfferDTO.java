package com.iiitb.academicerp.placement.dto;

import java.math.BigDecimal;
import java.util.List;

public record PlacementOfferDTO(
        Integer placementId,
        String organisationName,
        String organisationAddress,
        String profile,
        String description,
        Integer intake,
        BigDecimal minimumGrade,
        List<String> eligibleBranches,
        boolean applied
) {}
