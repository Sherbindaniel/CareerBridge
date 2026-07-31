package com.careerbridge.interview;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "practice_interview_session")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewSessionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "student_id", nullable = false)
    private UUID studentId;

    @Column(name = "resume_version_id")
    private UUID resumeVersionId;

    // Technical | HR | Mixed
    @Column(length = 20)
    private String mode;

    @Column(name = "overall_score")
    private Integer overallScore;

    @Column(name = "grammar_score")
    private Integer grammarScore;

    @Column(name = "technical_score")
    private Integer technicalScore;

    @Column(name = "confidence_score")
    private Integer confidenceScore;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;
}
