# 04 — JSON Contracts

All API responses follow a standard wrapper. All Gemini prompts must return pure JSON — never markdown.

---

## Standard Response Wrapper

Every API response uses this format:

```json
{
  "success": true,
  "message": "Resume reviewed successfully",
  "timestamp": "2026-07-28T12:00:00",
  "data": {}
}
```

Error response:

```json
{
  "success": false,
  "message": "Resume not found",
  "timestamp": "2026-07-28T12:00:00",
  "data": null,
  "error": {
    "code": "RESUME_NOT_FOUND",
    "details": "No resume found for studentId: UUID"
  }
}
```

---

## Student DTOs

### Create Student Request
```json
{
  "name": "Arun Kumar",
  "email": "arun@example.com",
  "phone": "9876543210",
  "college": "Anna University",
  "degree": "B.E.",
  "branch": "Computer Science",
  "graduationYear": 2026,
  "targetRole": "Backend Developer"
}
```

### Student Response
```json
{
  "studentId": "UUID",
  "name": "Arun Kumar",
  "email": "arun@example.com",
  "college": "Anna University",
  "branch": "Computer Science",
  "graduationYear": 2026,
  "targetRole": "Backend Developer",
  "createdAt": "2026-07-28T12:00:00"
}
```

---

## Agent 1 — Academic Profile DTOs

### Academic Profile Response (stored in DB, returned to frontend)
```json
{
  "studentId": "UUID",
  "semester": 6,
  "cgpa": 8.45,
  "skills": ["Java", "SQL", "Spring Boot"],
  "placementTopics": ["DBMS", "Operating Systems", "OOP"],
  "studyPlan": [
    { "topic": "DBMS", "priority": "HIGH" },
    { "topic": "OS", "priority": "MEDIUM" },
    { "topic": "OOP", "priority": "HIGH" }
  ]
}
```

---

## Agent 2 — Project DTOs

### Project Response
```json
{
  "studentId": "UUID",
  "projects": [
    {
      "projectId": "UUID",
      "title": "Online Examination System",
      "description": "Secure online exam platform with role-based access control",
      "difficulty": "Medium",
      "techStack": ["Spring Boot", "React", "PostgreSQL"],
      "github": "https://github.com/username/project",
      "status": "Completed"
    }
  ]
}
```

### Add Project Request
```json
{
  "studentId": "UUID",
  "title": "Team Task Manager",
  "description": "Collaborative task management platform",
  "difficulty": "Medium",
  "techStack": ["Node.js", "React", "MongoDB"],
  "github": "",
  "status": "In Progress"
}
```

---

## Agent 3 — Resume DTOs

### Resume Upload Request
Multipart form data:
```
resume.pdf   (file)
studentId    (string)
```

### Resume Review Input (assembled from DB by backend — NOT sent by frontend)
```json
{
  "studentId": "UUID",
  "resumeVersionId": "UUID",
  "targetRole": "Backend Developer",
  "resumeText": "Full plain text of resume...",
  "skills": ["Java", "Spring Boot", "SQL"],
  "projects": [
    {
      "title": "Online Examination System",
      "description": "Secure online exam platform",
      "techStack": ["Spring Boot", "React", "PostgreSQL"]
    }
  ]
}
```

### Resume Review Response (Gemini output, stored and returned)
```json
{
  "atsScore": 82,
  "strengths": [
    "Strong backend skills",
    "Relevant project experience"
  ],
  "missingKeywords": ["Docker", "Redis", "CI/CD", "Kubernetes"],
  "suggestions": [
    {
      "category": "Projects",
      "severity": "HIGH",
      "message": "Mention the authentication mechanism used in your project."
    },
    {
      "category": "Skills",
      "severity": "MEDIUM",
      "message": "Add Docker to your skills section."
    },
    {
      "category": "Summary",
      "severity": "LOW",
      "message": "Add a professional summary at the top of your resume."
    }
  ]
}
```

### Resume Suggestion Accept/Reject Request
```json
{
  "suggestionId": "UUID",
  "accepted": true
}
```

### Resume Response (GET /resumes/{studentId})
```json
{
  "resumeId": "UUID",
  "studentId": "UUID",
  "currentVersion": 3,
  "atsScore": 82,
  "pdfPath": "/uploads/resumes/UUID_v3.pdf",
  "suggestions": [
    {
      "suggestionId": "UUID",
      "category": "Skills",
      "severity": "MEDIUM",
      "message": "Add Docker to your skills section.",
      "accepted": null
    }
  ],
  "updatedAt": "2026-07-28T12:00:00"
}
```

---

## Agent 4 — Interview DTOs

### Start Interview Session Request
```json
{
  "studentId": "UUID",
  "resumeVersionId": "UUID",
  "mode": "Technical"
}
```

### Start Interview Session Response
```json
{
  "sessionId": "UUID",
  "studentId": "UUID",
  "mode": "Technical",
  "startedAt": "2026-07-28T12:00:00"
}
```

### Question Generation Request
```json
{
  "sessionId": "UUID",
  "resumeVersionId": "UUID",
  "targetRole": "Backend Developer",
  "previousScore": 72,
  "questionCount": 5
}
```

### Question Generation Response (Gemini output)
```json
{
  "questions": [
    {
      "questionId": "UUID",
      "category": "Technical",
      "difficulty": "Medium",
      "question": "Explain Dependency Injection in Spring Boot.",
      "expectedKeywords": ["IoC", "Beans", "Annotations", "@Autowired", "Container"]
    },
    {
      "questionId": "UUID",
      "category": "Behavioral",
      "difficulty": "Easy",
      "question": "Tell me about a challenge you faced in a project.",
      "expectedKeywords": ["Situation", "Task", "Action", "Result"]
    }
  ]
}
```

### Submit Answer Request (frontend → backend)
```json
{
  "sessionId": "UUID",
  "questionId": "UUID",
  "answer": "Dependency Injection is a design pattern where...",
  "thinkingTimeMs": 2400,
  "answerDurationMs": 18000,
  "speechRate": 132,
  "fillerCount": 3
}
```

Note: Answer text comes from browser's Web Speech API (speech-to-text). Audio is NOT sent to backend by default.

### Answer Feedback Response (Gemini output, stored and returned)
```json
{
  "feedbackId": "UUID",
  "grammarScore": 91,
  "fluencyScore": 84,
  "technicalScore": 86,
  "vocabularyScore": 81,
  "thinkingTime": 2.4,
  "speechRate": 132,
  "fillers": 3,
  "correctedAnswer": "Dependency Injection is a design pattern in which an object receives its dependencies from an external source rather than creating them itself.",
  "betterAnswer": "Dependency Injection is a core principle of the Spring IoC container. Instead of a class instantiating its own dependencies using 'new', Spring injects them via constructor injection or @Autowired. This promotes loose coupling and testability.",
  "tips": [
    "Speak slower — your speech rate is slightly high",
    "Use technical terms like 'IoC container' and 'loose coupling'",
    "Reduce filler words — you used 3 fillers in this answer"
  ]
}
```

---

## Agent 5 — Interview Evaluation DTOs

### Evaluate Session Request
```json
{
  "sessionId": "UUID"
}
```

### Evaluate Session Response
```json
{
  "sessionId": "UUID",
  "technicalScore": 88,
  "overallScore": 85,
  "summary": "Good backend knowledge. Needs improvement in system design concepts."
}
```

---

## Agent 6 — Confidence Report DTOs

### Confidence Report Request
```json
{
  "sessionId": "UUID"
}
```

### Confidence Report Response
```json
{
  "sessionId": "UUID",
  "confidence": 83,
  "eyeContact": 71,
  "voiceConfidence": 80,
  "posture": 75,
  "smileScore": 65,
  "emotion": "Slightly Nervous"
}
```

---

## Dashboard DTO

### GET /dashboard/{studentId} Response
```json
{
  "student": {
    "studentId": "UUID",
    "name": "Arun Kumar",
    "targetRole": "Backend Developer",
    "college": "Anna University"
  },
  "resume": {
    "resumeId": "UUID",
    "currentVersion": 3,
    "atsScore": 82
  },
  "projects": [
    {
      "projectId": "UUID",
      "title": "Online Examination System",
      "status": "Completed"
    }
  ],
  "resumeSuggestions": [
    {
      "category": "Skills",
      "severity": "MEDIUM",
      "message": "Add Docker",
      "accepted": null
    }
  ],
  "latestInterview": {
    "sessionId": "UUID",
    "overallScore": 85,
    "grammarScore": 91,
    "technicalScore": 88,
    "startedAt": "2026-07-28T12:00:00"
  },
  "confidence": {
    "confidence": 83,
    "eyeContact": 71,
    "emotion": "Slightly Nervous"
  },
  "progress": {
    "syllabusAnalyzed": true,
    "projectsAdded": true,
    "resumeUploaded": true,
    "practiceCompleted": true,
    "interviewCompleted": true
  }
}
```

---

## AI Operation Cache DTO

### Stored in `ai_operation` table
```json
{
  "operationType": "RESUME_REVIEW",
  "entityType": "resume_version",
  "entityId": "UUID",
  "promptHash": "sha256-hash-string",
  "modelName": "gemini-2.5-flash",
  "outputJson": { ... }
}
```

Valid `operationType` values:
- `RESUME_REVIEW`
- `QUESTION_GENERATION`
- `ANSWER_FEEDBACK`
- `SESSION_EVALUATION`
- `SYLLABUS_ANALYSIS`
- `PROJECT_SUGGESTION`
