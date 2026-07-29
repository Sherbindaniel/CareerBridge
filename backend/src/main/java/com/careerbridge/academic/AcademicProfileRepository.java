package com.careerbridge.academic;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AcademicProfileRepository extends JpaRepository<AcademicProfileEntity, UUID> {

    Optional<AcademicProfileEntity> findByStudentId(UUID studentId);

    boolean existsByStudentId(UUID studentId);
}
