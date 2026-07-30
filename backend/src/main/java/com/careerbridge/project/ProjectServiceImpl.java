package com.careerbridge.project;

import com.careerbridge.academic.AcademicProfileEntity;
import com.careerbridge.academic.AcademicProfileRepository;
import com.careerbridge.ai.gemini.GeminiService;
import com.careerbridge.common.exception.InvalidAiResponseException;
import com.careerbridge.common.util.AgentResponseValidator;
import com.careerbridge.common.util.UuidUtil;
import com.careerbridge.project.dto.ProjectRecommendRequest;
import com.careerbridge.project.dto.ProjectRecommendResponse;
import com.careerbridge.project.dto.ProjectRecommendationDto;
import com.careerbridge.project.prompt.ProjectMentorPrompts;
import com.careerbridge.student.StudentEntity;
import com.careerbridge.student.StudentRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;
    private final AgentResponseValidator responseValidator;
    private final ProjectRepository projectRepository;
    private final AcademicProfileRepository academicProfileRepository;
    private final StudentRepository studentRepository;

    public ProjectServiceImpl(
            GeminiService geminiService,
            ObjectMapper objectMapper,
            AgentResponseValidator responseValidator,
            ProjectRepository projectRepository,
            AcademicProfileRepository academicProfileRepository,
            StudentRepository studentRepository
    ) {
        this.geminiService = geminiService;
        this.objectMapper = objectMapper;
        this.responseValidator = responseValidator;
        this.projectRepository = projectRepository;
        this.academicProfileRepository = academicProfileRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    public ProjectRecommendResponse recommendProjects(ProjectRecommendRequest request) {
        Object syllabusAnalysis = request.syllabusAnalysis();
        String interests = request.studentInterests() != null ? request.studentInterests() : "";
        String techStack = request.preferredTechStack() != null ? request.preferredTechStack() : "";

        String studentName = "Student";
        String targetRole = "Backend Developer";
        String degree = "B.Tech";
        String branch = "Computer Science";

        UUID sId = UuidUtil.parseUuid(request.studentId());

        if (sId != null) {
            StudentEntity student = studentRepository.findById(sId).orElse(null);
            if (student != null) {
                if (student.getName() != null) studentName = student.getName();
                if (student.getTargetRole() != null) targetRole = student.getTargetRole();
                if (student.getDegree() != null) degree = student.getDegree();
                if (student.getBranch() != null) branch = student.getBranch();
            }

            if (syllabusAnalysis == null) {
                AcademicProfileEntity profile = academicProfileRepository.findByStudentId(sId).orElse(null);
                if (profile != null) {
                    if (profile.getPlacementTopics() != null) {
                        syllabusAnalysis = profile.getPlacementTopics();
                    } else if (profile.getSkills() != null) {
                        syllabusAnalysis = profile.getSkills();
                    }
                }
            }
        }

        String userPrompt;
        try {
            userPrompt = ProjectMentorPrompts.userPrompt(
                    studentName,
                    targetRole,
                    degree,
                    branch,
                    syllabusAnalysis,
                    interests,
                    techStack,
                    objectMapper
            );
        } catch (JsonProcessingException e) {
            throw new InvalidAiResponseException("Could not serialize syllabus analysis for prompt", e);
        }

        ProjectRecommendResponse response = geminiService.generateJson(
                ProjectMentorPrompts.SYSTEM_INSTRUCTION,
                userPrompt,
                ProjectRecommendResponse.class
        );
        responseValidator.validate(response);

        if (sId != null && response.projects() != null) {
            saveProjectsForStudent(sId, response.projects());
        }

        return response;
    }

    @Override
    public List<ProjectEntity> getProjectsByStudentId(UUID studentId) {
        return projectRepository.findByStudentId(studentId);
    }

    private void saveProjectsForStudent(UUID studentId, List<ProjectRecommendationDto> recommendations) {
        for (ProjectRecommendationDto dto : recommendations) {
            try {
                String stackJson = objectMapper.writeValueAsString(dto.techStack());
                String diff = "Medium";
                if (dto.difficulty() != null) {
                    if (dto.difficulty().toUpperCase().contains("EASY") || dto.difficulty().toUpperCase().contains("BEGINNER")) {
                        diff = "Easy";
                    } else if (dto.difficulty().toUpperCase().contains("HARD") || dto.difficulty().toUpperCase().contains("ADVANCED")) {
                        diff = "Hard";
                    }
                }
                ProjectEntity entity = ProjectEntity.builder()
                        .studentId(studentId)
                        .title(dto.projectName())
                        .description(dto.problemStatement())
                        .techStack(stackJson)
                        .difficulty(diff)
                        .status("Planned")
                        .build();

                projectRepository.save(entity);
            } catch (Exception ignored) {
            }
        }
    }
}
