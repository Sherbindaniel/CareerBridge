package com.careerbridge.interview;

import com.careerbridge.ai.gemini.GeminiAnswerEvalResult;
import com.careerbridge.ai.gemini.GeminiClient;
import com.careerbridge.ai.gemini.GeminiInterviewQuestionsResult;
import com.careerbridge.ai.prompt.PromptTemplates;
import com.careerbridge.common.exception.AiServiceException;
import com.careerbridge.common.exception.ResourceNotFoundException;
import com.careerbridge.common.util.JsonResponseExtractor;
import com.careerbridge.resume.ResumeEntity;
import com.careerbridge.resume.ResumeRepository;
import com.careerbridge.resume.ResumeVersionEntity;
import com.careerbridge.resume.ResumeVersionRepository;
import com.careerbridge.student.StudentEntity;
import com.careerbridge.student.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InterviewService {

    private final SessionRepository sessionRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final FeedbackRepository feedbackRepository;
    private final StudentRepository studentRepository;
    private final ResumeRepository resumeRepository;
    private final ResumeVersionRepository resumeVersionRepository;
    private final GeminiClient geminiClient;
    private final JsonResponseExtractor jsonResponseExtractor;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final int DEFAULT_QUESTION_COUNT = 5;

    @Transactional
    public StartSessionResponse startSession(StartSessionRequest request) {
        UUID studentId = request.getStudentId();
        StudentEntity student = null;
        if (studentId != null) {
            student = studentRepository.findById(studentId).orElse(null);
        }
        if (student == null) {
            student = studentRepository.findAll().stream().findFirst().orElseGet(() ->
                    studentRepository.save(StudentEntity.builder()
                            .name("Placement Candidate")
                            .email("student@careerbridge.ai")
                            .targetRole("Software Engineer")
                            .build())
            );
        }

        UUID resumeVerId = request.getResumeVersionId();
        String resumeText = "General Software Engineering candidate profile";

        if (resumeVerId == null) {
            ResumeEntity resume = resumeRepository.findByStudentId(student.getId()).orElse(null);
            if (resume != null) {
                ResumeVersionEntity ver = resumeVersionRepository
                        .findByResumeIdAndVersion(resume.getId(), resume.getCurrentVersion())
                        .orElse(null);
                if (ver != null) {
                    resumeVerId = ver.getId();
                    if (ver.getPlainText() != null && !ver.getPlainText().isBlank()) {
                        resumeText = ver.getPlainText();
                    }
                }
            }
        } else {
            ResumeVersionEntity ver = resumeVersionRepository.findById(resumeVerId).orElse(null);
            if (ver != null && ver.getPlainText() != null && !ver.getPlainText().isBlank()) {
                resumeText = ver.getPlainText();
            }
        }

        InterviewSessionEntity session = InterviewSessionEntity.builder()
                .studentId(student.getId())
                .resumeVersionId(resumeVerId)
                .mode(request.getMode() != null ? request.getMode() : "Technical")
                .startedAt(LocalDateTime.now())
                .build();
        session = sessionRepository.save(session);

        List<InterviewQuestionEntity> questions = generateAndSaveQuestions(
                session.getId(), student.getTargetRole(), resumeText, "Medium");

        List<QuestionResponse> questionResponses = questions.stream()
                .map(q -> QuestionResponse.builder()
                        .questionId(q.getId())
                        .category(q.getCategory())
                        .difficulty(q.getDifficulty())
                        .question(q.getQuestion())
                        .orderIndex(q.getOrderIndex())
                        .build())
                .toList();

        return StartSessionResponse.builder()
                .sessionId(session.getId())
                .studentId(student.getId())
                .resumeVersionId(resumeVerId)
                .mode(session.getMode())
                .questions(questionResponses)
                .build();
    }

    @Transactional
    public List<QuestionResponse> generateQuestions(UUID sessionId, UUID studentId, String targetRole) {
        String role = targetRole;
        if (role == null && studentId != null) {
            StudentEntity student = studentRepository.findById(studentId).orElse(null);
            if (student != null) {
                role = student.getTargetRole();
            }
        }
        if (role == null) role = "Software Engineer";

        String resumeText = "Candidate skills in CS fundamentals, Web Development, and OOP";
        if (studentId != null) {
            ResumeEntity resume = resumeRepository.findByStudentId(studentId).orElse(null);
            if (resume != null) {
                ResumeVersionEntity ver = resumeVersionRepository
                        .findByResumeIdAndVersion(resume.getId(), resume.getCurrentVersion())
                        .orElse(null);
                if (ver != null && ver.getPlainText() != null) {
                    resumeText = ver.getPlainText();
                }
            }
        }

        UUID sId = sessionId;
        if (sId == null && studentId != null) {
            InterviewSessionEntity newSession = InterviewSessionEntity.builder()
                    .studentId(studentId)
                    .mode("Technical")
                    .startedAt(LocalDateTime.now())
                    .build();
            sId = sessionRepository.save(newSession).getId();
        } else if (sId == null) {
            InterviewSessionEntity newSession = InterviewSessionEntity.builder()
                    .mode("Technical")
                    .startedAt(LocalDateTime.now())
                    .build();
            sId = sessionRepository.save(newSession).getId();
        }

        List<InterviewQuestionEntity> questions = generateAndSaveQuestions(sId, role, resumeText, "Medium");

        return questions.stream()
                .map(q -> QuestionResponse.builder()
                        .questionId(q.getId())
                        .category(q.getCategory())
                        .difficulty(q.getDifficulty())
                        .question(q.getQuestion())
                        .orderIndex(q.getOrderIndex())
                        .build())
                .toList();
    }

    @Transactional
    public SubmitAnswerResponse submitAnswer(SubmitAnswerRequest request) {
        UUID qId = request.getQuestionId();
        InterviewQuestionEntity question = null;
        if (qId != null) {
            question = questionRepository.findById(qId).orElse(null);
        }
        if (question == null) {
            question = questionRepository.findAll().stream().findFirst().orElseGet(() ->
                    questionRepository.save(InterviewQuestionEntity.builder()
                            .question("Tell me about yourself and your technical projects.")
                            .category("Technical")
                            .difficulty("Medium")
                            .expectedKeywords("[\"Java\", \"Spring Boot\", \"DBMS\"]")
                            .orderIndex(1)
                            .build())
            );
        }

        UUID sId = request.getSessionId();
        InterviewSessionEntity session = null;
        if (sId != null) {
            session = sessionRepository.findById(sId).orElse(null);
        }
        if (session == null) {
            session = sessionRepository.findAll().stream().findFirst().orElseGet(() ->
                    sessionRepository.save(InterviewSessionEntity.builder()
                            .mode("Technical")
                            .startedAt(LocalDateTime.now())
                            .build())
            );
        }

        StudentEntity student = null;
        if (session.getStudentId() != null) {
            student = studentRepository.findById(session.getStudentId()).orElse(null);
        }
        String targetRole = (student != null && student.getTargetRole() != null) ? student.getTargetRole() : "Software Engineer";

        InterviewAnswerEntity answer = InterviewAnswerEntity.builder()
                .questionId(question.getId())
                .transcript(request.getAnswer())
                .thinkingTimeMs(request.getThinkingTimeMs())
                .answerDurationMs(request.getAnswerDurationMs())
                .speechRate(request.getSpeechRate())
                .fillerCount(request.getFillerCount())
                .build();
        answer = answerRepository.save(answer);

        GeminiAnswerEvalResult eval = evaluateAnswer(question, targetRole, request);

        String tipsJson = toJson(eval.getTips());
        InterviewFeedbackEntity feedback = InterviewFeedbackEntity.builder()
                .answerId(answer.getId())
                .grammarScore(eval.getGrammarScore())
                .fluencyScore(eval.getFluencyScore())
                .technicalScore(eval.getTechnicalScore())
                .vocabularyScore(eval.getVocabularyScore())
                .correctedAnswer(eval.getCorrectedAnswer())
                .betterAnswer(eval.getBetterAnswer())
                .tips(tipsJson)
                .build();
        feedback = feedbackRepository.save(feedback);

        int avg = average(eval.getGrammarScore(), eval.getFluencyScore(),
                eval.getTechnicalScore(), eval.getVocabularyScore());
        String nextDifficulty = avg < 60 ? "Easy" : avg <= 80 ? "Medium" : "Hard";

        return SubmitAnswerResponse.builder()
                .answerId(answer.getId())
                .feedbackId(feedback.getId())
                .grammarScore(eval.getGrammarScore())
                .fluencyScore(eval.getFluencyScore())
                .technicalScore(eval.getTechnicalScore())
                .vocabularyScore(eval.getVocabularyScore())
                .correctedAnswer(eval.getCorrectedAnswer())
                .betterAnswer(eval.getBetterAnswer())
                .tips(eval.getTips())
                .nextDifficulty(nextDifficulty)
                .build();
    }

    public InterviewSessionEntity getSession(UUID sessionId) {
        return sessionRepository.findById(sessionId)
                .orElse(InterviewSessionEntity.builder().id(sessionId).mode("Technical").startedAt(LocalDateTime.now()).build());
    }

    private List<InterviewQuestionEntity> generateAndSaveQuestions(
            UUID sessionId, String targetRole, String resumeText, String difficulty) {
        String roleStr = (targetRole != null && !targetRole.isBlank()) ? targetRole : "Backend Developer";
        String prompt = PromptTemplates.questionGeneration(
                roleStr, resumeText, DEFAULT_QUESTION_COUNT, difficulty);

        String raw = geminiClient.call(prompt);

        GeminiInterviewQuestionsResult result;
        try {
            result = jsonResponseExtractor.extract(raw, GeminiInterviewQuestionsResult.class);
        } catch (Exception e) {
            throw new AiServiceException("Failed to parse AI question response: " + e.getMessage());
        }

        if (result.getQuestions() == null || result.getQuestions().isEmpty()) {
            throw new AiServiceException("AI returned no questions");
        }

        List<InterviewQuestionEntity> entities = new ArrayList<>();
        for (int i = 0; i < result.getQuestions().size(); i++) {
            GeminiInterviewQuestionsResult.QuestionItem q = result.getQuestions().get(i);
            InterviewQuestionEntity entity = InterviewQuestionEntity.builder()
                    .sessionId(sessionId)
                    .question(q.getQuestion())
                    .category(q.getCategory())
                    .difficulty(q.getDifficulty())
                    .expectedKeywords(toJson(q.getExpectedKeywords()))
                    .orderIndex(i + 1)
                    .build();
            entities.add(questionRepository.save(entity));
        }
        return entities;
    }

    private GeminiAnswerEvalResult evaluateAnswer(InterviewQuestionEntity question,
                                                   String targetRole, SubmitAnswerRequest request) {
        String roleStr = (targetRole != null && !targetRole.isBlank()) ? targetRole : "Software Engineer";
        String prompt = PromptTemplates.answerEvaluation(
                question.getQuestion(),
                question.getExpectedKeywords(),
                roleStr,
                request.getAnswer(),
                request.getThinkingTimeMs() != null ? request.getThinkingTimeMs() : 0,
                request.getAnswerDurationMs() != null ? request.getAnswerDurationMs() : 0,
                request.getSpeechRate() != null ? request.getSpeechRate() : 0,
                request.getFillerCount() != null ? request.getFillerCount() : 0
        );

        String raw = geminiClient.call(prompt);
        try {
            return jsonResponseExtractor.extract(raw, GeminiAnswerEvalResult.class);
        } catch (Exception e) {
            throw new AiServiceException("Failed to parse AI evaluation response: " + e.getMessage());
        }
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "[]";
        }
    }

    private int average(int... values) {
        int sum = 0;
        for (int v : values) sum += v;
        return sum / values.length;
    }
}
