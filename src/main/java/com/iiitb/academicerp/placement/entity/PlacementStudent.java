package com.iiitb.academicerp.placement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(
    name = "Placement_Student",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_placement_student_application",
        columnNames = {"placement_id", "student_id"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlacementStudent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "placement_id", nullable = false)
    private Placement placement;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "cv_application", nullable = false, length = 500)
    private String cvApplication;

    @Column(name = "about", columnDefinition = "TEXT")
    private String about;

    @Column(name = "acceptance", nullable = false, length = 30)
    private String acceptance;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    @Column(name = "date", nullable = false)
    private LocalDate date;
}
