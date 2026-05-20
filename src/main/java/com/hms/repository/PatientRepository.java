package com.hms.repository;

import com.hms.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    // Find patient by username (for login or context)
    Optional<Patient> findByUserUsername(String username);

    // Check if username already exists (for registration)
    boolean existsByUserUsername(String username);
}
