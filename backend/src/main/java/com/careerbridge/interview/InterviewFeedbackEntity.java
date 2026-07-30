package com.careerbridge.interview;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "interview_feedback")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewFeedbackEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "answer_id", nullable = false, unique = true)
    private UUID answerId;

    @Column(name = "grammar_score")
    private Integer grammarScore;

    @Column(name = "fluency_score")
    private Integer fluencyScore;

    @Column(name = "vocabulary_score")
    private Integer vocabularyScore;

    @Column(name = "technical_score")
    private Integer technicalScore;

    @Column(name = "corrected_answer", columnDefinition = "TEXT")
    private String correctedAnswer;

    @Column(name = "better_answer", columnDefinition = "TEXT")
    private String betterAnswer;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String tips;

    @Column(name = "prompt_text", columnDefinition = "TEXT")
    private String promptText;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
