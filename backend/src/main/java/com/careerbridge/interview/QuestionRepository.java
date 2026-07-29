package com.careerbridge.interview;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface QuestionRepository extends JpaRepository<InterviewQuestionEntity, UUID> {

    List<InterviewQuestionEntity> findAllBySessionIdOrderByOrderIndex(UUID sessionId);
}
