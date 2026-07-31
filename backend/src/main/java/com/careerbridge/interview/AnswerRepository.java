package com.careerbridge.interview;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AnswerRepository extends JpaRepository<InterviewAnswerEntity, UUID> {

    Optional<InterviewAnswerEntity> findByQuestionId(UUID questionId);
}
