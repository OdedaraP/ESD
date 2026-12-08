package com.iiitb.academicerp.placement.repository;

import com.iiitb.academicerp.placement.entity.PlacementFilter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PlacementFilterRepository extends JpaRepository<PlacementFilter, Integer> {

    @Query("""
        SELECT pf FROM PlacementFilter pf
        JOIN FETCH pf.placement
        LEFT JOIN FETCH pf.domain
        LEFT JOIN FETCH pf.specialisation
        """)
    List<PlacementFilter> findAllWithDetails();

    @Query("""
        SELECT pf FROM PlacementFilter pf
        JOIN FETCH pf.placement
        LEFT JOIN FETCH pf.domain
        LEFT JOIN FETCH pf.specialisation
        WHERE pf.placement.id = :placementId
        """)
    List<PlacementFilter> findByPlacementIdWithDetails(@Param("placementId") Integer placementId);
}
