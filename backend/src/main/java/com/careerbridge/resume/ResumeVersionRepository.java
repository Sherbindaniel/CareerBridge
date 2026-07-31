package com.careerbridge.resume;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResumeVersionRepository extends JpaRepository<ResumeVersionEntity, UUID> {

    List<ResumeVersionEntity> findAllByResumeIdOrderByVersionDesc(UUID resumeId);

    Optional<ResumeVersionEntity> findByResumeIdAndVersion(UUID resumeId, Integer version);
}
