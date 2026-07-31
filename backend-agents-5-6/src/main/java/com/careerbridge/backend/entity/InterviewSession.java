package com.careerbridge.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "interview_session")
public class InterviewSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    private String aptitudePerformance;

    @Column(columnDefinition = "TEXT")
    private String submittedCode;

    private String targetCompany;

    @Column(columnDefinition = "TEXT")
    private String generatedRoadmap;

    // Fields merged from legacy InterviewSessionEntity
    private String studentId;
    private String resumeVersionId;
    private String mode;
    private Integer overallScore;
    private Integer technicalScore;
    private Integer confidenceScore;
    private java.time.LocalDateTime startedAt;
    private java.time.LocalDateTime endedAt;

    // ===================================================
    // Multi-Agent Collaboration: Central Memory Columns
    // ===================================================

    /** Agent 1 / Registration: Original uploaded resume text */
    @Column(columnDefinition = "TEXT")
    private String originalResume;

    /** Agent 3 / ATS: AI-optimized resume HTML/text */
    @Column(columnDefinition = "TEXT")
    private String optimizedResume;

    /** Agent 7 / Practice Hub: Aptitude score (0-100) */
    private Integer aptitudeScore;

    /** Agent 7 / Practice Hub: Generated career roadmap */
    @Column(columnDefinition = "TEXT")
    private String roadmap;

    /** Agent 5 / Live Interview: Final interview feedback JSON */
    @Column(columnDefinition = "TEXT")
    private String interviewFeedback;
}

