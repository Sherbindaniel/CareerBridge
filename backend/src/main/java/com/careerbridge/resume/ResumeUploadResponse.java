package com.careerbridge.resume;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class ResumeUploadResponse {

    private UUID resumeId;
    private UUID resumeVersionId;
    private Integer version;
    private LocalDateTime createdAt;

    public static ResumeUploadResponse from(ResumeEntity resume, ResumeVersionEntity version) {
        return ResumeUploadResponse.builder()
                .resumeId(resume.getId())
                .resumeVersionId(version.getId())
                .version(version.getVersion())
                .createdAt(version.getCreatedAt())
                .build();
    }
}
