# 08 — Folder Structure

## Backend Package Structure

Organized by **feature**, not by layer. Each feature contains its own controller, service, repository, entity, and DTOs.

```
backend/
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── careerbridge/
        │           │
        │           ├── CareerBridgeApplication.java
        │           │
        │           ├── config/
        │           │   ├── WebConfig.java              ← CORS configuration
        │           │   └── GeminiConfig.java           ← Gemini API bean setup
        │           │
        │           ├── common/
        │           │   ├── response/
        │           │   │   └── ApiResponse.java        ← Standard response wrapper
        │           │   ├── exception/
        │           │   │   ├── GlobalExceptionHandler.java
        │           │   │   ├── ResourceNotFoundException.java
        │           │   │   └── AiServiceException.java
        │           │   └── util/
        │           │       ├── PdfExtractor.java       ← PDFBox utility
        │           │       └── PromptBuilder.java      ← Builds Gemini prompts from templates
        │           │
        │           ├── student/
        │           │   ├── StudentController.java
        │           │   ├── StudentService.java
        │           │   ├── StudentRepository.java
        │           │   ├── StudentEntity.java
        │           │   ├── CreateStudentRequest.java
        │           │   └── StudentResponse.java
        │           │
        │           ├── academic/
        │           │   ├── AcademicController.java     ← Agent 1
        │           │   ├── AcademicService.java
        │           │   ├── AcademicRepository.java
        │           │   ├── AcademicProfileEntity.java
        │           │   └── AcademicProfileResponse.java
        │           │
        │           ├── project/
        │           │   ├── ProjectController.java      ← Agent 2
        │           │   ├── ProjectService.java
        │           │   ├── ProjectRepository.java
        │           │   ├── ProjectEntity.java
        │           │   ├── AddProjectRequest.java
        │           │   └── ProjectResponse.java
        │           │
        │           ├── resume/
        │           │   ├── ResumeController.java       ← Agent 3
        │           │   ├── ResumeService.java
        │           │   ├── ResumeRepository.java
        │           │   ├── ResumeVersionRepository.java
        │           │   ├── ResumeSuggestionRepository.java
        │           │   ├── ResumeEntity.java
        │           │   ├── ResumeVersionEntity.java
        │           │   ├── ResumeSuggestionEntity.java
        │           │   ├── ResumeReviewRequest.java
        │           │   ├── ResumeReviewResponse.java
        │           │   └── SuggestionAcceptRequest.java
        │           │
        │           ├── interview/
        │           │   ├── InterviewController.java    ← Agent 4 + 5
        │           │   ├── InterviewService.java
        │           │   ├── QuestionService.java
        │           │   ├── AnswerService.java
        │           │   ├── SessionRepository.java
        │           │   ├── QuestionRepository.java
        │           │   ├── AnswerRepository.java
        │           │   ├── FeedbackRepository.java
        │           │   ├── InterviewSessionEntity.java
        │           │   ├── InterviewQuestionEntity.java
        │           │   ├── InterviewAnswerEntity.java
        │           │   ├── InterviewFeedbackEntity.java
        │           │   ├── StartSessionRequest.java
        │           │   ├── SubmitAnswerRequest.java
        │           │   └── FeedbackResponse.java
        │           │
        │           ├── analytics/
        │           │   ├── AnalyticsController.java    ← Agent 6
        │           │   ├── AnalyticsService.java
        │           │   ├── ConfidenceReportRepository.java
        │           │   ├── ConfidenceReportEntity.java
        │           │   ├── ConfidenceReportRequest.java
        │           │   └── ConfidenceReportResponse.java
        │           │
        │           ├── dashboard/
        │           │   ├── DashboardController.java
        │           │   ├── DashboardService.java
        │           │   └── DashboardResponse.java
        │           │
        │           └── ai/
        │               ├── gemini/
        │               │   └── GeminiClient.java       ← All Gemini API calls go here
        │               ├── prompt/
        │               │   └── PromptTemplates.java    ← All prompt strings as constants
        │               └── cache/
        │                   ├── AiOperationRepository.java
        │                   ├── AiOperationEntity.java
        │                   └── AiCacheService.java     ← Check cache before calling Gemini
        │
        └── resources/
            ├── application.properties
            └── db/
                └── schema.sql                          ← Optional: manual schema reference
```

---

## Frontend Folder Structure

```
frontend/
└── src/
    ├── App.jsx
    ├── main.jsx
    │
    ├── context/
    │   └── StudentContext.jsx      ← Global student/session state
    │
    ├── api/
    │   ├── studentApi.js
    │   ├── resumeApi.js
    │   ├── interviewApi.js
    │   └── dashboardApi.js
    │
    ├── pages/
    │   ├── OnboardingPage.jsx      ← Student registration
    │   ├── SyllabusPage.jsx        ← Upload syllabus (Agent 1)
    │   ├── ProjectsPage.jsx        ← View project suggestions (Agent 2)
    │   ├── ResumePage.jsx          ← Upload + review resume (Agent 3)
    │   ├── PracticePage.jsx        ← English speaking practice (Agent 4)
    │   ├── InterviewPage.jsx       ← Live mock interview (Agent 5 + 6)
    │   └── DashboardPage.jsx       ← Final performance dashboard
    │
    └── components/
        ├── layout/
        │   ├── Sidebar.jsx         ← Progress tracker
        │   └── Header.jsx
        ├── resume/
        │   ├── ResumeUpload.jsx
        │   └── SuggestionCard.jsx
        ├── interview/
        │   ├── QuestionCard.jsx
        │   ├── SpeechInput.jsx     ← Web Speech API integration
        │   └── FeedbackCard.jsx
        └── analytics/
            └── ConfidencePanel.jsx ← MediaPipe webcam analysis
```

---

## Naming Conventions

| Type | Convention | Example |
|------|-----------|---------|
| Entity class | `{Feature}Entity` | `ResumeEntity`, `StudentEntity` |
| Repository | `{Feature}Repository` | `ResumeRepository` |
| Service | `{Feature}Service` | `ResumeService` |
| Controller | `{Feature}Controller` | `ResumeController` |
| Request DTO | `{Action}{Feature}Request` | `CreateStudentRequest`, `SubmitAnswerRequest` |
| Response DTO | `{Feature}Response` | `ResumeResponse`, `FeedbackResponse` |
| React page | `{Feature}Page.jsx` | `ResumePage.jsx` |
| React component | `{Feature}{Type}.jsx` | `SuggestionCard.jsx` |
| API file | `{feature}Api.js` | `resumeApi.js` |

---

## Git Branch Strategy

```
main (protected)
  │
  ├── member-1-branch    ← Agent 1 + Agent 2
  ├── member-2-branch    ← Agent 3 + Agent 4
  └── member-3-branch    ← Agent 5 + Agent 6 + Frontend
```

Merge to `main` only after testing. Never push broken code to `main`.
