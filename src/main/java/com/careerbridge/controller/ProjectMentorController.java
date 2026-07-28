package com.careerbridge.controller;

import com.careerbridge.dto.agent2.ProjectRecommendRequest;
import com.careerbridge.dto.agent2.ProjectRecommendResponse;
import com.careerbridge.service.ProjectMentorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agent2")
public class ProjectMentorController {

    private final ProjectMentorService projectMentorService;

    public ProjectMentorController(ProjectMentorService projectMentorService) {
        this.projectMentorService = projectMentorService;
    }

    /**
     * Recommend 5 portfolio projects using Agent 1 output plus student preferences.
     */
    @PostMapping("/recommend-projects")
    public ResponseEntity<ProjectRecommendResponse> recommendProjects(
            @Valid @RequestBody ProjectRecommendRequest request
    ) {
        ProjectRecommendResponse result = projectMentorService.recommendProjects(request);
        return ResponseEntity.ok(result);
    }
}
