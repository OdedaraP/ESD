package com.iiitb.academicerp.placement.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Specialisation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Specialisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "specialisation_id")
    private Integer specialisationId;

    @Column(name = "code", nullable = false, unique = true, length = 30)
    private String code;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "year")
    private Integer year;

    @Column(name = "credits_required")
    private Integer creditsRequired;
}
