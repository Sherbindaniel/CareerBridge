package com.careerbridge.interview;

import com.careerbridge.common.util.UuidUtil;
import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class SubmitAnswerRequest {

    private UUID sessionId;
    private UUID questionId;

    @NotBlank(message = "Answer cannot be empty")
    private String answer;

    private Integer thinkingTimeMs;
    private Integer answerDurationMs;
    private Integer speechRate;
    private Integer fillerCount;

    @JsonSetter("sessionId")
    public void setSessionIdRaw(Object raw) {
        if (raw != null) {
            this.sessionId = UuidUtil.parseUuidOrDefault(raw.toString());
        }
    }

    @JsonSetter("questionId")
    public void setQuestionIdRaw(Object raw) {
        if (raw != null) {
            this.questionId = UuidUtil.parseUuidOrDefault(raw.toString());
        }
    }
}
