package com.careerbridge.backend.repository;

import com.careerbridge.backend.entity.InterviewSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SessionRepository extends JpaRepository<InterviewSession, Long> {
}
