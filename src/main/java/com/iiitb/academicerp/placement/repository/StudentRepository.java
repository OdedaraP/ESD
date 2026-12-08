package com.iiitb.academicerp.placement.repository;

import com.iiitb.academicerp.placement.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Integer> {
    Optional<Student> findByEmailIgnoreCase(String email);
}
