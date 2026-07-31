package com.careerbridge.interview;

import com.careerbridge.common.util.UuidUtil;
import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class StartSessionRequest {

    private UUID studentId;
    private UUID resumeVersionId;

    // Technical | HR | Mixed
    private String mode = "Technical";

    @JsonSetter("studentId")
    public void setStudentIdRaw(Object raw) {
        if (raw != null) {
            this.studentId = UuidUtil.parseUuidOrDefault(raw.toString());
        }
    }

    @JsonSetter("resumeVersionId")
    public void setResumeVersionIdRaw(Object raw) {
        if (raw != null) {
            this.resumeVersionId = UuidUtil.parseUuid(raw.toString());
        }
    }
}
