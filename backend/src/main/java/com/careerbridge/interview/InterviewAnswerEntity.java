package com.careerbridge.interview;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "interview_answer")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewAnswerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "question_id", nullable = false, unique = true)
    private UUID questionId;

    // Optional: only if recording is saved
    @Column(name = "audio_path", length = 500)
    private String audioPath;

    // Speech-to-text output from browser
    @Column(columnDefinition = "TEXT")
    private String transcript;

    // Time before student started speaking (ms)
    @Column(name = "thinking_time_ms")
    private Integer thinkingTimeMs;

    // Total speaking duration (ms)
    @Column(name = "answer_duration_ms")
    private Integer answerDurationMs;

    // Words per minute
    @Column(name = "speech_rate")
    private Integer speechRate;

    // Count of "um", "uh", "like", etc.
    @Column(name = "filler_count")
    private Integer fillerCount;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
