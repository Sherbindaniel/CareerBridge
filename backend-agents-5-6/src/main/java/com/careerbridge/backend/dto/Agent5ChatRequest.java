package com.careerbridge.backend.dto;

import java.util.List;

public class Agent5ChatRequest {
    private String userResponse;
    private List<String> interviewHistory;

    public String getUserResponse() {
        return userResponse;
    }

    public void setUserResponse(String userResponse) {
        this.userResponse = userResponse;
    }

    public List<String> getInterviewHistory() {
        return interviewHistory;
    }

    public void setInterviewHistory(List<String> interviewHistory) {
        this.interviewHistory = interviewHistory;
    }

    private List<java.util.Map<String, Object>> recentEvents;

    public List<java.util.Map<String, Object>> getRecentEvents() {
        return recentEvents;
    }

    public void setRecentEvents(List<java.util.Map<String, Object>> recentEvents) {
        this.recentEvents = recentEvents;
    }

    private String parsedResume;
    private String generatedRoadmap;
    private String attentionStatus;

    public String getParsedResume() {
        return parsedResume;
    }

    public void setParsedResume(String parsedResume) {
        this.parsedResume = parsedResume;
    }

    public String getGeneratedRoadmap() {
        return generatedRoadmap;
    }

    public void setGeneratedRoadmap(String generatedRoadmap) {
        this.generatedRoadmap = generatedRoadmap;
    }

    public String getAttentionStatus() {
        return attentionStatus;
    }

    public void setAttentionStatus(String attentionStatus) {
        this.attentionStatus = attentionStatus;
    }

    // Session ID for fetching multi-agent context from DB
    private String sessionId;

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}
