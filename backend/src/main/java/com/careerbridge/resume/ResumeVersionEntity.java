package com.careerbridge.resume;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "resume_version")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeVersionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "resume_id", nullable = false)
    private UUID resumeId;

    @Column(nullable = false)
    private Integer version;

    @Column(name = "pdf_path", length = 500)
    private String pdfPath;

    @Column(name = "plain_text", columnDefinition = "TEXT")
    private String plainText;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "resume_json", columnDefinition = "jsonb")
    private String resumeJson;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
