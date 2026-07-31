package com.careerbridge.project;

import com.careerbridge.common.util.UuidUtil;
import com.careerbridge.project.dto.ProjectRecommendRequest;
import com.careerbridge.project.dto.ProjectRecommendResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping({"/api/projects/suggest", "/api/agent2/recommend-projects"})
    public ResponseEntity<ProjectRecommendResponse> suggestProjects(
            @Valid @RequestBody ProjectRecommendRequest request
    ) {
        ProjectRecommendResponse result = projectService.recommendProjects(request);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/api/projects/{studentId}")
    public ResponseEntity<List<ProjectEntity>> getProjects(@PathVariable String studentId) {
        UUID sId = UuidUtil.parseUuid(studentId);
        return ResponseEntity.ok(projectService.getProjectsByStudentId(sId));
    }
}
