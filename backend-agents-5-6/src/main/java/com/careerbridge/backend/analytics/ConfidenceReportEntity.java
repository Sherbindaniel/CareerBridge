package com.careerbridge.backend.analytics;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "confidence_report")
@Getter @Setter
public class ConfidenceReportEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(name = "eye_contact")
    private Integer eyeContact;

    private Integer posture;

    @Column(name = "smile_score")
    private Integer smileScore;

    @Column(name = "voice_confidence")
    private Integer voiceConfidence;

    @Column(name = "emotion_summary")
    private String emotionSummary;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
