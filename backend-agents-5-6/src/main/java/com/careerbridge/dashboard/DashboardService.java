package com.careerbridge.dashboard;

import com.careerbridge.academic.AcademicProfileEntity;
import com.careerbridge.academic.AcademicProfileRepository;
import com.careerbridge.academic.dto.SubjectPriorityDto;
import com.careerbridge.academic.dto.SyllabusAnalysisResponse;
import com.careerbridge.interview.PracticeSessionRepository;
import com.careerbridge.project.ProjectEntity;
import com.careerbridge.project.ProjectRepository;
import com.careerbridge.resume.ResumeEntity;
import com.careerbridge.resume.ResumeRepository;
import com.careerbridge.student.StudentEntity;
import com.careerbridge.student.StudentRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardService.class);

    private final StudentRepository studentRepository;
    private final AcademicProfileRepository academicProfileRepository;
    private final ProjectRepository projectRepository;
    private final ResumeRepository resumeRepository;
    private final PracticeSessionRepository sessionRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, Object> getStudentDashboard(UUID studentId) {
        Map<String, Object> dashboard = new HashMap<>();

        // 1. Fetch Student Entity strictly for this specific student UUID
        StudentEntity student = studentRepository.findById(studentId).orElse(null);
        dashboard.put("student", student);

        // 2. Fetch Academic Profile strictly for this specific student UUID
        AcademicProfileEntity academicProfile = academicProfileRepository.findByStudentId(studentId).orElse(null);
        dashboard.put("academicProfile", academicProfile);

        // 3. Deserialize stored syllabus analysis JSON
        SyllabusAnalysisResponse academicAnalysis = null;
        if (academicProfile != null && academicProfile.getPlacementTopics() != null && !academicProfile.getPlacementTopics().isBlank()) {
            String json = academicProfile.getPlacementTopics().trim();
            try {
                if (json.startsWith("{")) {
                    academicAnalysis = objectMapper.readValue(json, SyllabusAnalysisResponse.class);
                } else if (json.startsWith("[")) {
                    List<SubjectPriorityDto> priorities = objectMapper.readValue(json, new TypeReference<List<SubjectPriorityDto>>() {});
                    academicAnalysis = new SyllabusAnalysisResponse(
                            priorities, null, null, null, null, null,
                            "Curriculum parsed from uploaded syllabus files.",
                            null, null, null, null, null, null, null
                    );
                }
            } catch (Exception e) {
                log.warn("Could not deserialize academic profile JSON for student {}: {}", studentId, e.getMessage());
            }
        }
        dashboard.put("academicAnalysis", academicAnalysis);

        // 4. Fetch Projects strictly for this specific student UUID
        List<ProjectEntity> projects = projectRepository.findByStudentId(studentId);
        dashboard.put("projects", projects);
        dashboard.put("projectsCount", projects != null ? projects.size() : 0);

        // 5. Fetch Resume strictly for this specific student UUID
        ResumeEntity resume = resumeRepository.findByStudentId(studentId).orElse(null);
        dashboard.put("resume", resume);
        dashboard.put("resumeAtsScore", resume != null && resume.getAtsScore() != null ? resume.getAtsScore() : 0);

        var sessions = sessionRepository.findByStudentId(studentId);
        dashboard.put("interviewSessionsCount", sessions != null ? sessions.size() : 0);

        return dashboard;
    }
}
