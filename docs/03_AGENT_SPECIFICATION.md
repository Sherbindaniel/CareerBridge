# 03 — Agent Specification

Each agent is an independent service inside the Spring Boot backend. They share one PostgreSQL database but never call each other directly.

---

## Agent 1 — Syllabus & Academic Analyzer

**Owner:** Member 1
**Package:** `com.careerbridge.academic`

### Purpose
Scan the uploaded college syllabus PDF, identify high-priority placement topics, and generate a personalized study roadmap.

### Responsibilities
- Extract text from uploaded syllabus PDF
- Identify topics relevant to current placement trends (DBMS, OS, OOP, DSA, etc.)
- Assign priority levels (HIGH / MEDIUM / LOW) to each topic
- Generate a structured study plan
- Store results in `academic_profile`

### Reads
- `student` (for target role and branch)

### Writes
- `academic_profile`

### Never Writes
- `resume`, `projects`, `interview_session`

### AI Dependency
- Gemini: Extracts and classifies topics from raw syllabus text

### Input
- Syllabus PDF (multipart upload)
- `studentId`

### Output
```json
{
  "studentId": "UUID",
  "semester": 6,
  "cgpa": 8.45,
  "skills": ["Java", "SQL"],
  "placementTopics": ["DBMS", "Operating Systems", "OOP"],
  "studyPlan": [
    { "topic": "DBMS", "priority": "HIGH" },
    { "topic": "OS", "priority": "MEDIUM" }
  ]
}
```

### Failure Cases
- PDF is unreadable → return 400 with message "Could not extract text from PDF"
- Gemini returns malformed JSON → retry once, then return 500

---

## Agent 2 — Project & Portfolio Mentor

**Owner:** Member 1
**Package:** `com.careerbridge.project`

### Purpose
Suggest real-world projects based on the student's tech stack and target role. Provide architecture guidance and step-by-step build instructions.

### Responsibilities
- Read student's skills and target role
- Suggest 2–3 relevant projects with architecture details
- Provide tech stack recommendations per project
- Store project suggestions in `projects` table

### Reads
- `student` (target role)
- `academic_profile` (skills, placement topics)

### Writes
- `projects`

### Never Writes
- `resume`, `academic_profile`, `interview_session`

### AI Dependency
- Gemini: Generates project ideas, architecture, and tech stack based on student profile

### Input
```json
{
  "studentId": "UUID",
  "skills": ["Java", "Spring Boot"],
  "targetRole": "Backend Developer"
}
```

### Output
```json
{
  "studentId": "UUID",
  "projects": [
    {
      "projectId": "UUID",
      "title": "Online Examination System",
      "description": "Secure online exam platform with role-based access",
      "difficulty": "Medium",
      "techStack": ["Spring Boot", "React", "PostgreSQL"],
      "github": "",
      "status": "Planned"
    }
  ]
}
```

### Failure Cases
- No skills found for student → return 404 "Academic profile not found"
- Gemini timeout → return 503 "AI service temporarily unavailable"

---

## Agent 3 — Resume Recommendation Agent

**Owner:** Member 2
**Package:** `com.careerbridge.resume`

### Purpose
Review the student's uploaded resume, generate an ATS score, identify missing keywords, and provide actionable improvement suggestions based on target role.

### Responsibilities
- Accept resume PDF upload
- Extract plain text and structured JSON from PDF
- Store three representations: PDF path, plain text, resume JSON
- Call Gemini with resume text + student profile
- Generate ATS score and suggestions
- Store results in `resume`, `resume_version`, `resume_suggestion`
- Create a new version on every edit (never overwrite)
- Allow students to accept or reject each suggestion

### Reads
- `student` (target role)
- `academic_profile` (skills)
- `projects` (for context)

### Writes
- `resume`
- `resume_version`
- `resume_suggestion`
- `ai_operation` (cache)

### Never Writes
- `projects`, `academic_profile`, `interview_session`

### AI Dependency
- Gemini: Analyzes resume text against target role, returns ATS score and suggestions

### Input (assembled from DB, not from frontend)
```json
{
  "studentId": "UUID",
  "resumeVersionId": "UUID",
  "targetRole": "Backend Developer",
  "resumeText": "...",
  "skills": ["Java", "Spring Boot"],
  "projects": [
    {
      "title": "Online Examination System",
      "description": "...",
      "techStack": ["Spring Boot", "React"]
    }
  ]
}
```

### Gemini Output (stored directly)
```json
{
  "atsScore": 82,
  "strengths": ["Strong backend skills", "Relevant project experience"],
  "missingKeywords": ["Docker", "Redis", "CI/CD"],
  "suggestions": [
    {
      "category": "Projects",
      "severity": "HIGH",
      "message": "Mention authentication mechanism used in the project."
    },
    {
      "category": "Skills",
      "severity": "MEDIUM",
      "message": "Add Docker to skills section."
    }
  ]
}
```

### Failure Cases
- PDF text extraction fails → return 400
- Student has no academic profile → proceed with resume text only
- Gemini returns non-JSON → retry once, then return 500

---

## Agent 4 — Spoken English & Communication Coach

**Owner:** Member 2
**Package:** `com.careerbridge.interview`

### Purpose
Generate adaptive interview questions based on the student's resume and target role. Evaluate spoken answers for grammar, fluency, vocabulary, and technical accuracy. Provide corrected and improved answers.

### Responsibilities
- Generate interview questions from resume + target role
- Adjust difficulty based on previous answer quality (adaptive)
- Receive transcribed answer text from frontend (Web Speech API)
- Evaluate answer using Gemini
- Store question, answer, and feedback
- Track speech metrics: thinking time, speech rate, filler count

### Reads
- `resume_version` (resume text for question generation)
- `student` (target role)
- `interview_question` (previous answers for adaptive difficulty)
- `interview_answer` (previous scores for difficulty adjustment)

### Writes
- `interview_question`
- `interview_answer`
- `interview_feedback`
- `ai_operation` (cache)

### Never Writes
- `resume`, `projects`, `academic_profile`

### AI Dependency
- Gemini: Question generation + answer evaluation

### Adaptive Difficulty Logic
```
Previous answer score < 60  → next question difficulty = Easy
Previous answer score 60–80 → next question difficulty = Medium
Previous answer score > 80  → next question difficulty = Hard
```

### Question Generation Input
```json
{
  "resumeVersionId": "UUID",
  "targetRole": "Backend Developer",
  "previousScore": 72,
  "questionCount": 5
}
```

### Question Generation Output (Gemini)
```json
{
  "questions": [
    {
      "questionId": 1,
      "category": "Technical",
      "difficulty": "Medium",
      "question": "Explain Dependency Injection in Spring Boot.",
      "expectedKeywords": ["IoC", "Beans", "Annotations", "@Autowired"]
    }
  ]
}
```

### Answer Evaluation Input (from frontend)
```json
{
  "sessionId": "UUID",
  "questionId": "UUID",
  "answer": "Dependency Injection allows...",
  "thinkingTimeMs": 2400,
  "answerDurationMs": 18000,
  "speechRate": 132,
  "fillerCount": 3
}
```

### Answer Evaluation Output (Gemini)
```json
{
  "grammarScore": 91,
  "fluencyScore": 84,
  "technicalScore": 86,
  "vocabularyScore": 81,
  "correctedAnswer": "...",
  "betterAnswer": "...",
  "tips": ["Speak slower", "Use technical terms like IoC container"]
}
```

### Failure Cases
- No resume found for student → return 404
- Empty answer submitted → return 400 "Answer cannot be empty"
- Gemini timeout → return 503

---

## Agent 5 — 3D Avatar Interviewer

**Owner:** Member 3
**Package:** `com.careerbridge.interview` (shared with Agent 4)

### Purpose
Conduct a live mock interview using a 3D avatar. Read the student's resume and previous answers to generate follow-up and counter-questions in real time.

### Responsibilities
- Start an interview session
- Read resume and project data
- Generate contextual follow-up questions
- Compute overall technical score at session end
- Store session summary

### Reads
- `resume_version`
- `projects`
- `interview_answer` (for follow-up generation)
- `interview_feedback`

### Writes
- `interview_session` (overall_score, technical_score)

### AI Dependency
- Gemini: Follow-up question generation, session summary
- HeyGen or D-ID API: 3D avatar video generation

### Input
```json
{ "sessionId": "UUID" }
```

### Output
```json
{
  "technicalScore": 88,
  "summary": "Good backend knowledge. Needs improvement in system design."
}
```

---

## Agent 6 — Confidence & Emotional Analytics

**Owner:** Member 3
**Package:** `com.careerbridge.analytics`

### Purpose
Analyze live webcam feed during the interview to track eye contact, posture, facial expressions, and voice confidence. Generate a confidence score and behavioral feedback.

### Responsibilities
- Access webcam feed via browser (MediaPipe or OpenCV)
- Track: eye contact, posture, smile, emotion
- Analyze voice: confidence, trembling, pauses
- Generate confidence report at session end

### Reads
- `interview_session` (to link report)

### Writes
- `confidence_report`

### Never Writes
- `resume`, `projects`, `interview_question`

### AI Dependency
- MediaPipe (browser-based) or OpenCV for facial analysis
- Optional: Gemini for emotion summary text

### Input
```json
{ "sessionId": "UUID" }
```

### Output
```json
{
  "confidence": 83,
  "eyeContact": 71,
  "voiceConfidence": 80,
  "posture": 75,
  "emotion": "Slightly Nervous"
}
```
