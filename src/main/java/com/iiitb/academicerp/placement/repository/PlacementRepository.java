package com.iiitb.academicerp.placement.repository;

import com.iiitb.academicerp.placement.entity.Placement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PlacementRepository extends JpaRepository<Placement, Integer> {

    @Query("SELECT p FROM Placement p JOIN FETCH p.organisation ORDER BY p.id ASC")
    List<Placement> findAllWithOrganisation();
}
