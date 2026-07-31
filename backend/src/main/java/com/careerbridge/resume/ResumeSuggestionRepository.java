package com.careerbridge.resume;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ResumeSuggestionRepository extends JpaRepository<ResumeSuggestionEntity, UUID> {

    List<ResumeSuggestionEntity> findAllByResumeVersionId(UUID resumeVersionId);

    List<ResumeSuggestionEntity> findAllByResumeVersionIdAndAcceptedIsNull(UUID resumeVersionId);
}
