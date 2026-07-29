package com.careerbridge.resume;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "resume_suggestion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeSuggestionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "resume_version_id", nullable = false)
    private UUID resumeVersionId;

    // Skills | Projects | Summary | Education | Keywords | Formatting
    @Column(length = 50)
    private String category;

    // HIGH | MEDIUM | LOW
    @Column(length = 20)
    private String severity;

    @Column(columnDefinition = "TEXT")
    private String suggestion;

    // null = pending, true = accepted, false = rejected
    private Boolean accepted;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
