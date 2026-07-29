package com.careerbridge.student;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class StudentResponse {

    private UUID studentId;
    private String name;
    private String email;
    private String college;
    private String branch;
    private Integer graduationYear;
    private String targetRole;
    private LocalDateTime createdAt;

    public static StudentResponse from(StudentEntity entity) {
        return StudentResponse.builder()
                .studentId(entity.getId())
                .name(entity.getName())
                .email(entity.getEmail())
                .college(entity.getCollege())
                .branch(entity.getBranch())
                .graduationYear(entity.getGraduationYear())
                .targetRole(entity.getTargetRole())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
