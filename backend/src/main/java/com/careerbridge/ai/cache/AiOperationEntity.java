package com.careerbridge.ai.cache;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ai_operation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiOperationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // RESUME_REVIEW | QUESTION_GENERATION | ANSWER_FEEDBACK | SESSION_EVALUATION
    @Column(name = "operation_type", length = 50, nullable = false)
    private String operationType;

    // resume_version | interview_answer | etc.
    @Column(name = "entity_type", length = 50)
    private String entityType;

    @Column(name = "entity_id")
    private UUID entityId;

    // SHA-256 hash of the prompt input — used for cache lookup
    @Column(name = "prompt_hash", length = 64, nullable = false)
    private String promptHash;

    @Column(name = "model_name", length = 50)
    private String modelName;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "output_json", columnDefinition = "jsonb", nullable = false)
    private String outputJson;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
