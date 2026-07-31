package com.careerbridge.resume;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ResumeRepository extends JpaRepository<ResumeEntity, UUID> {

    Optional<ResumeEntity> findByStudentId(UUID studentId);

    boolean existsByStudentId(UUID studentId);
}
