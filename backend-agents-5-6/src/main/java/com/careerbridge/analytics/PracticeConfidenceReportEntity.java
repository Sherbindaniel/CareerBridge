package com.careerbridge.analytics;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "confidence_report")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PracticeConfidenceReportEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "session_id", nullable = false, unique = true)
    private UUID sessionId;

    @Column(name = "eye_contact")
    private Integer eyeContact;

    private Integer posture;

    @Column(name = "smile_score")
    private Integer smileScore;

    @Column(name = "voice_confidence")
    private Integer voiceConfidence;

    // "Slightly Nervous" | "Confident" | "Anxious"
    @Column(name = "emotion_summary", length = 100)
    private String emotionSummary;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
