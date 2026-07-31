package com.careerbridge.backend.dto;

public class AptitudeRequest {
    private String aptitudeLevel;
    private String codingLevel;

    public String getAptitudeLevel() {
        return aptitudeLevel;
    }

    public void setAptitudeLevel(String aptitudeLevel) {
        this.aptitudeLevel = aptitudeLevel;
    }

    public String getCodingLevel() {
        return codingLevel;
    }

    public void setCodingLevel(String codingLevel) {
        this.codingLevel = codingLevel;
    }
}
