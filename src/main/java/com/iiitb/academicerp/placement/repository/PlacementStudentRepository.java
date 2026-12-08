package com.iiitb.academicerp.placement.repository;

import com.iiitb.academicerp.placement.entity.PlacementStudent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PlacementStudentRepository extends JpaRepository<PlacementStudent, Integer> {

    boolean existsByPlacement_IdAndStudent_StudentId(Integer placementId, Integer studentId);

    @Query("""
        SELECT ps FROM PlacementStudent ps
        JOIN FETCH ps.placement p
        JOIN FETCH p.organisation
        JOIN FETCH ps.student s
        LEFT JOIN FETCH s.domain
        LEFT JOIN FETCH s.specialisation
        WHERE s.studentId = :studentId
        ORDER BY ps.date DESC, ps.id DESC
        """)
    List<PlacementStudent> findByStudentIdWithDetails(@Param("studentId") Integer studentId);

    @Query("""
        SELECT ps FROM PlacementStudent ps
        JOIN FETCH ps.placement p
        JOIN FETCH p.organisation
        JOIN FETCH ps.student s
        LEFT JOIN FETCH s.domain
        LEFT JOIN FETCH s.specialisation
        ORDER BY ps.date DESC, ps.id DESC
        """)
    List<PlacementStudent> findAllWithDetails();
}
