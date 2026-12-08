package com.iiitb.academicerp.placement.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Domains")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Domain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "domain_id")
    private Integer domainId;

    @Column(name = "program", nullable = false, length = 100)
    private String program;

    @Column(name = "batch", nullable = false, length = 20)
    private String batch;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "qualification", length = 100)
    private String qualification;
}
