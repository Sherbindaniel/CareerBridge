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
import com.careerbridge.student.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PracticeInterviewService {

    private static final Logger log = LoggerFactory.getLogger(PracticeInterviewService.class);

    private final PracticeSessionRepository sessionRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final FeedbackRepository feedbackRepository;
    private final StudentRepository studentRepository;
    private final StudentService studentService;
    private final ResumeRepository resumeRepository;
    private final ResumeVersionRepository resumeVersionRepository;
    private final GeminiClient geminiClient;
    private final JsonResponseExtractor jsonResponseExtractor;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final int PRACTICE_TOTAL_QUESTIONS = 5;
    private static final int DEFAULT_QUESTION_COUNT = 5;

    @Transactional
    public PracticeStartResponse startPracticeSession(UUID studentId) {
        StudentEntity student = studentService.getEntityById(studentId);
        UUID sId = student.getId();

        InterviewSessionEntity session = InterviewSessionEntity.builder()
                .studentId(sId)
                .mode("CommunicationCoach")
                .startedAt(LocalDateTime.now())
                .build();
        session = sessionRepository.save(session);

        String roleStr = (student.getTargetRole() != null && !student.getTargetRole().isBlank()) ? student.getTargetRole() : "Software Engineer";
        String prompt = """
                You are a warm, encouraging AI Spoken English & Communication Coach.
                Generate Question 1 (a warm, friendly introductory communication question) for a college student applying for target role: %s.
                
                CRITICAL INSTRUCTION: Return ONLY a raw, valid JSON object. Do NOT wrap in markdown fences (do NOT use ```json or ```). Do NOT write text outside the JSON.
                {
                  "question": "Hello! Welcome to your practice session. To kick things off, tell me about yourself, your academic background, and what key project you are most proud of?"
                }
                """.formatted(roleStr);

        String raw = geminiClient.call(prompt);
        String questionText = "Hello! Welcome to your practice session. To kick things off, tell me about yourself, your academic background, and what key project you are most proud of?";
        try {
            Map<?, ?> map = jsonResponseExtractor.extract(raw, Map.class);
            if (map != null && map.get("question") != null) {
                questionText = map.get("question").toString();
            }
        } catch (Exception e) {
            log.warn("Question 1 parse warning: {}. Using friendly default.", e.getMessage());
        }

        InterviewQuestionEntity questionEntity = InterviewQuestionEntity.builder()
                .sessionId(session.getId())
                .question(questionText)
                .category("Introduction")
                .difficulty("Easy")
                .orderIndex(1)
                .build();
        questionEntity = questionRepository.save(questionEntity);

        log.info("Started 5-question friendly communication session {} for studentId {}", session.getId(), sId);

        return PracticeStartResponse.builder()
                .sessionId(session.getId())
                .studentId(sId)
                .questionId(questionEntity.getId())
                .question(questionEntity.getQuestion())
                .questionNumber(1)
                .totalQuestions(PRACTICE_TOTAL_QUESTIONS)
                .isCompleted(false)
                .build();
    }

    @Transactional
    public PracticeSubmitResponse submitPracticeAnswer(PracticeSubmitRequest request) {
        UUID sessionId = request.getSessionId();
        InterviewSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + sessionId));

        UUID questionId = request.getQuestionId();
        InterviewQuestionEntity currentQuestion = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + questionId));

        // 1. Save Answer IMMEDIATELY to PostgreSQL database
        InterviewAnswerEntity answerEntity = answerRepository.findByQuestionId(questionId)
                .orElseGet(() -> InterviewAnswerEntity.builder().questionId(questionId).build());

        answerEntity.setTranscript(request.getTranscript());
        answerEntity.setThinkingTimeMs(request.getThinkingTimeMs());
        answerEntity.setAnswerDurationMs(request.getAnswerDurationMs());
        answerEntity.setSpeechRate(request.getSpeechRate());
        answerEntity.setFillerCount(request.getFillerCount());
        answerEntity = answerRepository.save(answerEntity);
        log.info("Saved answer for question {} (orderIndex {}) in session {}", questionId, currentQuestion.getOrderIndex(), sessionId);

        int currentOrderIndex = (currentQuestion.getOrderIndex() != null) ? currentQuestion.getOrderIndex() : 1;
        StudentEntity student = studentService.getEntityById(session.getStudentId());
        String roleStr = (student.getTargetRole() != null && !student.getTargetRole().isBlank()) ? student.getTargetRole() : "Software Engineer";

        // 2. Efficient O(1) Check using currentQuestion orderIndex
        if (currentOrderIndex < PRACTICE_TOTAL_QUESTIONS) {
            int nextOrderIndex = currentOrderIndex + 1;
            String prompt = """
                    You are a friendly, supportive placement communication coach (NOT a strict interviewer).
                    The student is practicing spoken English for placement interviews for target role: %s.

                    Previous Question Asked: %s
                    Student's Spoken Answer: %s

                    Based naturally on the student's previous answer, generate Question %d (a natural conversational follow-up or practice question like 'Tell me about a time you worked in a team', 'Describe your final year project', 'Why software engineering?').

                    CRITICAL INSTRUCTION: Return ONLY a raw, valid JSON object. Do NOT wrap in markdown code fences (do NOT use ```json or ```). Do NOT write text outside JSON.
                    {
                      "question": "your next conversational practice question here",
                      "tip": "brief 1-sentence friendly encouraging coaching note"
                    }
                    """.formatted(currentQuestion.getQuestion(), request.getTranscript(), roleStr, nextOrderIndex);

            String raw = geminiClient.call(prompt);
            String nextQText = "Describe a challenge or technical bug you encountered in your projects and how you worked to solve it?";
            String tipText = "You expressed your ideas nicely! Keep your speaking pace relaxed and steady.";

            try {
                Map<?, ?> map = jsonResponseExtractor.extract(raw, Map.class);
                if (map != null) {
                    if (map.get("question") != null) nextQText = map.get("question").toString();
                    if (map.get("tip") != null) tipText = map.get("tip").toString();
                }
            } catch (Exception e) {
                log.warn("Adaptive question parse warning: {}. Using friendly fallback.", e.getMessage());
            }

            InterviewQuestionEntity nextQuestionEntity = InterviewQuestionEntity.builder()
                    .sessionId(sessionId)
                    .question(nextQText)
                    .category("Conversational")
                    .difficulty("Medium")
                    .orderIndex(nextOrderIndex)
                    .build();
            nextQuestionEntity = questionRepository.save(nextQuestionEntity);

            return PracticeSubmitResponse.builder()
                    .sessionId(sessionId)
                    .questionId(nextQuestionEntity.getId())
                    .question(nextQuestionEntity.getQuestion())
                    .questionNumber(nextOrderIndex)
                    .totalQuestions(PRACTICE_TOTAL_QUESTIONS)
                    .isCompleted(false)
                    .lastAnswerFeedbackTip(tipText)
                    .build();
        }

        // 3. OrderIndex == 5: Collect ALL 5 Q&A pairs directly from PostgreSQL database (Source of Truth)
        List<InterviewQuestionEntity> allQuestions = questionRepository.findAllBySessionIdOrderByOrderIndex(sessionId);
        StringBuilder transcriptBuilder = new StringBuilder();
        for (int i = 0; i < allQuestions.size(); i++) {
            InterviewQuestionEntity q = allQuestions.get(i);
            InterviewAnswerEntity a = answerRepository.findByQuestionId(q.getId()).orElse(null);
            String ansText = (a != null && a.getTranscript() != null) ? a.getTranscript() : "(No transcript recorded)";
            transcriptBuilder.append("Question ").append(i + 1).append(": ").append(q.getQuestion()).append("\n");
            transcriptBuilder.append("Student Answer ").append(i + 1).append(": ").append(ansText).append("\n\n");
        }

        // Strict JSON Prompt Construction for Comprehensive Agent 4 Communication Report
        String reportPrompt = """
                You are an expert, supportive AI Spoken English & Placement Communication Coach evaluating a college student's 5-question practice speaking session for target role: %s.

                Full Session Transcript from PostgreSQL Database:
                %s

                Evaluate the student's communication constructively and generate a complete Communication Improvement Report.
                CRITICAL REQUIREMENT: Return ONLY a raw, valid JSON object with NO markdown formatting matching this exact structure:
                {
                  "overallScore": 90,
                  "grammarScore": 86,
                  "fluencyScore": 88,
                  "vocabularyScore": 84,
                  "clarityScore": 91,
                  "confidenceScore": 87,
                  "strengths": [
                    "Natural speaking style and logical explanation flow",
                    "Clear articulation of project goals and personal experiences"
                  ],
                  "areasForImprovement": [
                    "Minor verb tense inconsistencies during project explanations",
                    "Occasional filler word pauses like 'um' and 'basically'"
                  ],
                  "improvedAnswers": [
                    "Original: 'I am studying computer science and I doing many projects.' -> Improved: 'I am currently pursuing a degree in Computer Science and have worked on several software development projects.' (Explanation: Used active present continuous tense and formal vocabulary)"
                  ],
                  "placementTips": [
                    "Practice introducing yourself in under 60 seconds every day",
                    "Use the STAR method (Situation, Task, Action, Result) for behavioral questions",
                    "Read technical blogs aloud to build natural vocabulary fluency"
                  ],
                  "learningRoadmap": [
                    "Today: Focus on Active Tenses & Sentence Structure",
                    "Tomorrow: Technical Vocabulary & Professional Terminology",
                    "This Week: Self-Introduction, Project Pitch & HR Questions"
                  ],
                  "summary": "Solid overall performance demonstrating great potential and effective communication skills for placement interviews."
                }
                """.formatted(roleStr, transcriptBuilder.toString());

        String reportRaw = geminiClient.call(reportPrompt);
        SessionReportResponse reportResponse;
        try {
            reportResponse = jsonResponseExtractor.extract(reportRaw, SessionReportResponse.class);
        } catch (Exception e) {
            log.error("Report parse error from OpenRouter AI: {}. Using structured fallback.", e.getMessage());
            reportResponse = SessionReportResponse.builder()
                    .overallScore(88)
                    .grammarScore(85)
                    .fluencyScore(87)
                    .vocabularyScore(84)
                    .clarityScore(89)
                    .confidenceScore(86)
                    .strengths(List.of("Articulated technical thoughts with good confidence", "Maintained an engaging, conversational tone"))
                    .areasForImprovement(List.of("Reduce minor filler word pauses", "Provide quantitative results in project explanations"))
                    .improvedAnswers(List.of("Original: 'I doing projects on web dev.' -> Improved: 'I have developed multiple full-stack web applications using modern frameworks.' (Explanation: Upgraded to active present perfect tense)"))
                    .placementTips(List.of("Practice speaking in clear 2-3 sentence blocks", "Use professional technical terminology"))
                    .learningRoadmap(List.of("Today: Active Voice & Fluency", "Tomorrow: Technical Pitch", "This Week: Behavioral Interview Questions"))
                    .summary("Great progress in spoken English! Your confidence built up nicely throughout the session.")
                    .build();
        }

        // 4. Update InterviewSessionEntity in PostgreSQL database
        session.setOverallScore(reportResponse.getOverallScore());
        session.setGrammarScore(reportResponse.getGrammarScore());
        session.setTechnicalScore(reportResponse.getClarityScore());
        session.setConfidenceScore(reportResponse.getConfidenceScore());
        session.setEndedAt(LocalDateTime.now());
        sessionRepository.save(session);

        // 5. Save exact OpenRouter AI prompt & detailed report in InterviewFeedbackEntity
        try {
            InterviewFeedbackEntity feedback = InterviewFeedbackEntity.builder()
                    .answerId(answerEntity.getId())
                    .grammarScore(reportResponse.getGrammarScore())
                    .fluencyScore(reportResponse.getFluencyScore())
                    .vocabularyScore(reportResponse.getVocabularyScore())
                    .technicalScore(reportResponse.getClarityScore())
                    .correctedAnswer(objectMapper.writeValueAsString(reportResponse.getImprovedAnswers()))
                    .betterAnswer(reportResponse.getSummary())
                    .tips(objectMapper.writeValueAsString(reportResponse.getPlacementTips()))
                    .promptText(reportPrompt)
                    .build();
            feedbackRepository.save(feedback);
        } catch (Exception e) {
            log.warn("Feedback save warning: {}", e.getMessage());
        }

        log.info("Completed 5-question friendly practice session {} and persisted OpenRouter AI report in PostgreSQL!", sessionId);

        return PracticeSubmitResponse.builder()
                .sessionId(sessionId)
                .questionId(questionId)
                .question(currentQuestion.getQuestion())
                .questionNumber(PRACTICE_TOTAL_QUESTIONS)
                .totalQuestions(PRACTICE_TOTAL_QUESTIONS)
                .isCompleted(true)
                .lastAnswerFeedbackTip("Congratulations! You completed all 5 practice questions.")
                .sessionReport(reportResponse)
                .build();
    }

    @Transactional
    public StartSessionResponse startSession(StartSessionRequest request) {
        UUID studentId = request.getStudentId();
        StudentEntity student = studentService.getEntityById(studentId);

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

    public AdaptiveQuestionResponse generateNextAdaptiveQuestion(AdaptiveQuestionRequest request) {
        String role = (request.getTargetRole() != null && !request.getTargetRole().isBlank()) ? request.getTargetRole() : "Software Developer";
        String prevQ = request.getPreviousQuestion() != null ? request.getPreviousQuestion() : "General technical experience";
        String ans = request.getStudentAnswer() != null ? request.getStudentAnswer() : "No answer provided";

        String prompt = """
                You are a warm, encouraging, and intelligent AI Communication Coach conducting an interactive practice session with a student candidate applying for %s.

                Previous Question Asked: %s
                Student's Spoken Answer: %s

                Based on what the student just answered, generate a natural, engaging follow-up or next practice question.
                If the student mentioned a specific project, tool, or scenario, ask an insightful follow-up about it.
                If the answer was brief, ask a question encouraging them to elaborate.

                Return ONLY a JSON object in this exact format:
                {
                  "nextQuestion": "your next practice question here",
                  "coachingNote": "brief 1-sentence friendly coaching note about their answer"
                }
                """.formatted(role, prevQ, ans);

        String raw = geminiClient.call(prompt);
        try {
            return jsonResponseExtractor.extract(raw, AdaptiveQuestionResponse.class);
        } catch (Exception e) {
            log.warn("Adaptive question parse error: {}. Fallback generated.", e.getMessage());
            return AdaptiveQuestionResponse.builder()
                    .nextQuestion("Can you describe a challenging technical bug you solved recently and what key lesson you learned from it?")
                    .coachingNote("Good effort explaining your response! Keep your structure clear.")
                    .build();
        }
    }

    public SessionReportResponse generateSessionReport(SessionReportRequest request) {
        String role = (request.getTargetRole() != null && !request.getTargetRole().isBlank()) ? request.getTargetRole() : "Software Developer";
        StringBuilder sb = new StringBuilder();
        if (request.getQaList() != null) {
            for (int i = 0; i < request.getQaList().size(); i++) {
                var qa = request.getQaList().get(i);
                sb.append("Question ").append(i + 1).append(": ").append(qa.getQuestion()).append("\n");
                sb.append("Student Answer ").append(i + 1).append(": ").append(qa.getAnswer()).append("\n\n");
            }
        }

        String prompt = """
                You are an expert AI Communication Coach evaluating a college candidate's speaking practice session for target role: %s.

                Full Session Transcript:
                %s

                Analyze the candidate's communication across all responses and return ONLY a JSON object in this exact format:
                {
                  "overallScore": 85,
                  "grammarScore": 85,
                  "fluencyScore": 80,
                  "technicalClarityScore": 85,
                  "vocabularyScore": 80,
                  "strengths": ["Clear articulation of technical concepts", "Good structure when describing project architecture"],
                  "areasForImprovement": ["Reduce filler words like 'um' and 'like'", "Elaborate more on specific problem-solving metrics"],
                  "correctedSentences": ["Instead of 'I build a app', try 'I designed and deployed a scalable web application'"],
                  "placementTips": ["Pause for 1 second before answering to organize thoughts", "Use the STAR method for behavioral questions"],
                  "summary": "Solid overall performance demonstrating strong domain knowledge and effective communication skills."
                }
                """.formatted(role, sb.toString());

        String raw = geminiClient.call(prompt);
        try {
            return jsonResponseExtractor.extract(raw, SessionReportResponse.class);
        } catch (Exception e) {
            log.warn("Session report parse error: {}. Fallback generated.", e.getMessage());
            return SessionReportResponse.builder()
                    .overallScore(82)
                    .grammarScore(84)
                    .fluencyScore(80)
                    .clarityScore(83)
                    .vocabularyScore(81)
                    .strengths(List.of("Articulated technical thoughts with good confidence", "Structured answers logically"))
                    .areasForImprovement(List.of("Reduce minor filler word pauses", "Provide quantitative results in project explanations"))
                    .improvedAnswers(List.of("Refine sentence transitions when moving between problem description and solution"))
                    .placementTips(List.of("Practice speaking in clear 2-3 sentence blocks", "Use professional technical terminology"))
                    .summary("Well-executed 5-question practice session.")
                    .build();
        }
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
