# 05 — API Design

All endpoints are domain-driven. No `/agent3/...` or `/agent4/...` style URLs.

Base URL: `http://localhost:8080/api`

---

## Student Endpoints

### POST /students
Create a new student profile.

**Request Body:** `CreateStudentRequest`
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

**Response:** `201 Created`
```json
{
  "success": true,
  "message": "Student created successfully",
  "data": { "studentId": "UUID", ... }
}
```

**Errors:**
- `400` — Validation failed (missing name, invalid email)
- `409` — Email already exists

---

### GET /students/{studentId}
Get student profile.

**Response:** `200 OK`

**Errors:**
- `404` — Student not found

---

## Academic Endpoints (Agent 1)

### POST /academic/upload
Upload syllabus PDF and trigger Agent 1 analysis.

**Request:** Multipart form
```
file: syllabus.pdf
studentId: UUID
semester: 6
cgpa: 8.45
```

**Response:** `200 OK`
```json
{
  "success": true,
  "message": "Syllabus analyzed successfully",
  "data": { "studyPlan": [...], "placementTopics": [...] }
}
```

**Errors:**
- `400` — Invalid PDF or unreadable content
- `404` — Student not found

---

### GET /academic/{studentId}
Get academic profile.

**Response:** `200 OK`

---

## Project Endpoints (Agent 2)

### POST /projects/suggest
Trigger Agent 2 to generate project suggestions.

**Request Body:**
```json
{ "studentId": "UUID" }
```

**Response:** `200 OK` — List of suggested projects

---

### POST /projects
Manually add a project.

**Request Body:** `AddProjectRequest`

**Response:** `201 Created`

---

### GET /projects/{studentId}
Get all projects for a student.

**Response:** `200 OK`

---

## Resume Endpoints (Agent 3)

### POST /resumes/upload
Upload resume PDF. Extracts text and stores three representations.

**Request:** Multipart form
```
file: resume.pdf
studentId: UUID
```

**Response:** `201 Created`
```json
{
  "success": true,
  "message": "Resume uploaded successfully",
  "data": { "resumeId": "UUID", "version": 1 }
}
```

**Errors:**
- `400` — Invalid PDF
- `409` — Resume already exists (use PUT to update)

---

### POST /resumes/review
Trigger Agent 3 to review the current resume version.

**Request Body:**
```json
{ "studentId": "UUID" }
```

Backend assembles full context from DB. Frontend does NOT send resume text.

**Response:** `200 OK`
```json
{
  "success": true,
  "data": {
    "atsScore": 82,
    "strengths": [...],
    "missingKeywords": [...],
    "suggestions": [...]
  }
}
```

**Errors:**
- `404` — No resume found for student
- `503` — Gemini service unavailable

---

### PATCH /resumes/suggestions/{suggestionId}
Accept or reject a resume suggestion.

**Request Body:**
```json
{ "accepted": true }
```

**Response:** `200 OK`

---

### GET /resumes/{studentId}
Get current resume with all suggestions.

**Response:** `200 OK`

---

## Interview Endpoints (Agent 4 + 5)

### POST /interviews/start
Start a new interview session.

**Request Body:**
```json
{
  "studentId": "UUID",
  "resumeVersionId": "UUID",
  "mode": "Technical"
}
```

**Response:** `201 Created`
```json
{
  "success": true,
  "data": { "sessionId": "UUID", "startedAt": "..." }
}
```

---

### POST /interviews/questions
Generate adaptive questions for the session.

**Request Body:**
```json
{
  "sessionId": "UUID",
  "questionCount": 5
}
```

Backend reads resume, target role, and previous scores from DB to determine difficulty.

**Response:** `200 OK` — List of questions

---

### POST /interviews/answer
Submit a transcribed answer.

**Request Body:**
```json
{
  "sessionId": "UUID",
  "questionId": "UUID",
  "answer": "...",
  "thinkingTimeMs": 2400,
  "answerDurationMs": 18000,
  "speechRate": 132,
  "fillerCount": 3
}
```

**Response:** `200 OK` — Feedback from Agent 4

---

### POST /interviews/evaluate
Trigger Agent 5 to compute final session score.

**Request Body:**
```json
{ "sessionId": "UUID" }
```

**Response:** `200 OK`
```json
{
  "success": true,
  "data": { "technicalScore": 88, "overallScore": 85, "summary": "..." }
}
```

---

### GET /interviews/{sessionId}
Get full interview session with questions, answers, and feedback.

**Response:** `200 OK`

---

## Analytics Endpoints (Agent 6)

### POST /analytics/confidence
Submit confidence report from frontend (after webcam analysis).

**Request Body:**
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

**Response:** `201 Created`

---

### GET /analytics/{sessionId}
Get confidence report for a session.

**Response:** `200 OK`

---

## Dashboard Endpoint

### GET /dashboard/{studentId}
Aggregates all data into one response. Frontend calls this single endpoint.

**Response:** `200 OK` — Full dashboard JSON (see `04_JSON_CONTRACTS.md`)

---

## HTTP Status Code Reference

| Code | Meaning |
|------|---------|
| `200` | OK — successful GET or action |
| `201` | Created — successful POST that creates a resource |
| `400` | Bad Request — validation error or malformed input |
| `404` | Not Found — resource does not exist |
| `409` | Conflict — duplicate resource (e.g., email already exists) |
| `500` | Internal Server Error — unexpected backend error |
| `503` | Service Unavailable — Gemini API is down or timed out |

---

## Complete Endpoint Summary

```
POST   /api/students
GET    /api/students/{studentId}

POST   /api/academic/upload
GET    /api/academic/{studentId}

POST   /api/projects/suggest
POST   /api/projects
GET    /api/projects/{studentId}

POST   /api/resumes/upload
POST   /api/resumes/review
PATCH  /api/resumes/suggestions/{suggestionId}
GET    /api/resumes/{studentId}

POST   /api/interviews/start
POST   /api/interviews/questions
POST   /api/interviews/answer
POST   /api/interviews/evaluate
GET    /api/interviews/{sessionId}

POST   /api/analytics/confidence
GET    /api/analytics/{sessionId}

GET    /api/dashboard/{studentId}
```
