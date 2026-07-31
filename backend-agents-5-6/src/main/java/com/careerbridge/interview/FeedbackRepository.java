package com.careerbridge.interview;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FeedbackRepository extends JpaRepository<InterviewFeedbackEntity, UUID> {

    Optional<InterviewFeedbackEntity> findByAnswerId(UUID answerId);
}
