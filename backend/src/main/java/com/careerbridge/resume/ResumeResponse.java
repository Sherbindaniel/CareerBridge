package com.careerbridge.resume;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class ResumeResponse {

    private UUID resumeId;
    private UUID studentId;
    private Integer currentVersion;
    private UUID currentVersionId;
    private Integer atsScore;
    private LocalDateTime updatedAt;
    private List<SuggestionResponse> suggestions;

    public static ResumeResponse from(ResumeEntity resume,
                                       ResumeVersionEntity version,
                                       List<SuggestionResponse> suggestions) {
        return ResumeResponse.builder()
                .resumeId(resume.getId())
                .studentId(resume.getStudentId())
                .currentVersion(resume.getCurrentVersion())
                .currentVersionId(version.getId())
                .atsScore(resume.getAtsScore())
                .updatedAt(resume.getUpdatedAt())
                .suggestions(suggestions)
                .build();
    }
}
