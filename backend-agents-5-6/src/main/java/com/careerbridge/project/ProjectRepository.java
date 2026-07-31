package com.careerbridge.project;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<ProjectEntity, UUID> {

    List<ProjectEntity> findAllByStudentId(UUID studentId);

    List<ProjectEntity> findByStudentId(UUID studentId);

    long countByStudentId(UUID studentId);
}
