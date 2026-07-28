package com.careerbridge.service;

import com.careerbridge.dto.agent1.SyllabusAnalysisResponse;
import com.careerbridge.dto.agent2.ProjectRecommendRequest;
import com.careerbridge.dto.agent2.ProjectRecommendResponse;

public interface ProjectMentorService {

    ProjectRecommendResponse recommendProjects(ProjectRecommendRequest request);
}
