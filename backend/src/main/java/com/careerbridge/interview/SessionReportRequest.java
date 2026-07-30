package com.careerbridge.interview;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionReportRequest {
    private String targetRole;
    private List<QaPair> qaList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QaPair {
        private String question;
        private String answer;
    }
}
