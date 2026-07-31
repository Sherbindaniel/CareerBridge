package com.careerbridge.project;

import com.careerbridge.project.dto.ProjectRecommendRequest;
import com.careerbridge.project.dto.ProjectRecommendResponse;

import java.util.List;
import java.util.UUID;

public interface ProjectService {
    ProjectRecommendResponse recommendProjects(ProjectRecommendRequest request);
    List<ProjectEntity> getProjectsByStudentId(UUID studentId);
}
