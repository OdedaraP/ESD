package com.iiitb.academicerp.placement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "Placement")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Placement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "organisation", nullable = false)
    private Organisation organisation;

    @Column(name = "profile", nullable = false, length = 150)
    private String profile;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "intake", nullable = false)
    private Integer intake;

    @Column(name = "minimum_grade", nullable = false, precision = 4, scale = 2)
    private BigDecimal minimumGrade;
}
