package com.careerbridge.interview;

import com.careerbridge.ai.gemini.GeminiAnswerEvalResult;
import com.careerbridge.ai.gemini.GeminiClient;
import com.careerbridge.ai.gemini.GeminiInterviewQuestionsResult;
import com.careerbridge.ai.prompt.PromptTemplates;
import com.careerbridge.common.exception.AiServiceException;
import com.careerbridge.common.exception.ResourceNotFoundException;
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
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final int DEFAULT_QUESTION_COUNT = 5;

    @Transactional
    public StartSessionResponse startSession(StartSessionRequest request) {
        StudentEntity student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        ResumeVersionEntity resumeVersion = resumeVersionRepository.findById(request.getResumeVersionId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume version not found"));

        InterviewSessionEntity session = InterviewSessionEntity.builder()
                .studentId(student.getId())
                .resumeVersionId(resumeVersion.getId())
                .mode(request.getMode())
                .startedAt(LocalDateTime.now())
                .build();
        session = sessionRepository.save(session);

        List<InterviewQuestionEntity> questions = generateAndSaveQuestions(
                session.getId(), student.getTargetRole(), resumeVersion.getPlainText(), "Medium");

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
                .resumeVersionId(resumeVersion.getId())
                .mode(session.getMode())
                .questions(questionResponses)
                .build();
    }

    @Transactional
    public SubmitAnswerResponse submitAnswer(SubmitAnswerRequest request) {
        InterviewQuestionEntity question = questionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

        // Validate session exists
        sessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));

        InterviewSessionEntity session = sessionRepository.findById(request.getSessionId()).get();
        StudentEntity student = studentRepository.findById(session.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        // Save answer
        InterviewAnswerEntity answer = InterviewAnswerEntity.builder()
                .questionId(question.getId())
                .transcript(request.getAnswer())
                .thinkingTimeMs(request.getThinkingTimeMs())
                .answerDurationMs(request.getAnswerDurationMs())
                .speechRate(request.getSpeechRate())
                .fillerCount(request.getFillerCount())
                .build();
        answer = answerRepository.save(answer);

        // Call Gemini for evaluation
        GeminiAnswerEvalResult eval = evaluateAnswer(question, student.getTargetRole(), request);

        // Save feedback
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

        // Compute next difficulty based on average score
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

    private List<InterviewQuestionEntity> generateAndSaveQuestions(
            UUID sessionId, String targetRole, String resumeText, String difficulty) {
        String prompt = PromptTemplates.questionGeneration(
                targetRole, resumeText, DEFAULT_QUESTION_COUNT, difficulty);

        String raw = geminiClient.call(prompt);

        GeminiInterviewQuestionsResult result;
        try {
            result = objectMapper.readValue(raw, GeminiInterviewQuestionsResult.class);
        } catch (Exception e) {
            throw new AiServiceException("Failed to parse Gemini question response: " + e.getMessage());
        }

        if (result.getQuestions() == null || result.getQuestions().isEmpty()) {
            throw new AiServiceException("Gemini returned no questions");
        }

        List<InterviewQuestionEntity> entities = new java.util.ArrayList<>();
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
        String prompt = PromptTemplates.answerEvaluation(
                question.getQuestion(),
                question.getExpectedKeywords(),
                targetRole,
                request.getAnswer(),
                request.getThinkingTimeMs() != null ? request.getThinkingTimeMs() : 0,
                request.getAnswerDurationMs() != null ? request.getAnswerDurationMs() : 0,
                request.getSpeechRate() != null ? request.getSpeechRate() : 0,
                request.getFillerCount() != null ? request.getFillerCount() : 0
        );

        String raw = geminiClient.call(prompt);
        try {
            return objectMapper.readValue(raw, GeminiAnswerEvalResult.class);
        } catch (Exception e) {
            throw new AiServiceException("Failed to parse Gemini evaluation response: " + e.getMessage());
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
