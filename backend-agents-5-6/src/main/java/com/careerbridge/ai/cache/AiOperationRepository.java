package com.careerbridge.ai.cache;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AiOperationRepository extends JpaRepository<AiOperationEntity, UUID> {

    Optional<AiOperationEntity> findByPromptHash(String promptHash);
}
