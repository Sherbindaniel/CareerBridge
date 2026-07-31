package com.careerbridge.resume;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "resume")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "student_id", nullable = false, unique = true)
    private UUID studentId;

    @Column(name = "current_version", nullable = false)
    @Builder.Default
    private Integer currentVersion = 1;

    @Column(name = "pdf_path", length = 500)
    private String pdfPath;

    // Extracted once, reused by all agents
    @Column(name = "plain_text", columnDefinition = "TEXT")
    private String plainText;

    // Structured JSON sections for AI
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "resume_json", columnDefinition = "jsonb")
    private String resumeJson;

    @Column(name = "ats_score")
    private Integer atsScore;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
