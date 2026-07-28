# CareerBridge AI — Agents 1 & 2 (REST API)

Spring Boot 3 / Java 21 backend for hackathon integration. Exposes two JSON APIs powered by **Google Gemini**.

| Agent | Endpoint | Purpose |
|-------|----------|---------|
| **1 — Syllabus & Academic Analyzer** | `POST /api/agent1/analyze-syllabus` | Syllabus → structured academic & placement analysis |
| **2 — Project & Portfolio Mentor** | `POST /api/agent2/recommend-projects` | Agent 1 JSON + interests → **5** project plans |

Base URL (local): `http://localhost:8080`

---

## Quick start (developers & integrators)

### Prerequisites

- Java 21
- Maven 3.9+
- Gemini API key from [Google AI Studio](https://aistudio.google.com/apikey) (typically starts with `AIza...`)

### Run locally

```powershell
cd C:\Agent_verse
$env:GEMINI_API_KEY = "your-gemini-api-key"
mvn spring-boot:run
```

Health check:

```http
GET /api/health
```

Response: `{ "status": "UP", "application": "CareerBridge AI" }`

### Configuration

| Property | Env variable | Default |
|----------|--------------|---------|
| `careerbridge.gemini.api-key` | `GEMINI_API_KEY` | *(required)* |
| `careerbridge.gemini.model` | — | `gemini-2.0-flash` |
| `server.port` | — | `8080` |

See `src/main/resources/application-example.yml`. **Do not commit real API keys.**

CORS is enabled for `/api/**` for frontend teams.

---

## Agent 1 — Analyze syllabus

### Option A: JSON body (syllabus text)

```http
POST /api/agent1/analyze-syllabus
Content-Type: application/json
```

**Request body**

```json
{
  "syllabusText": "Unit I: Introduction to OOP... (min 50 characters)",
  "courseName": "Data Structures and Algorithms",
  "semester": "Semester 3"
}
```

| Field | Required | Notes |
|-------|----------|--------|
| `syllabusText` | Yes | 50–100,000 characters |
| `courseName` | No | Max 200 chars |
| `semester` | No | Max 100 chars |

**Success:** `200 OK` — JSON body (see schema below).

**Example (curl)**

```bash
curl -s -X POST http://localhost:8080/api/agent1/analyze-syllabus \
  -H "Content-Type: application/json" \
  -d "{\"syllabusText\":\"Unit 1: Arrays and Linked Lists. Unit 2: Stacks and Queues. Unit 3: Trees and Graphs. Object oriented programming basics.\",\"courseName\":\"DSA\",\"semester\":\"3\"}"
```

### Option B: PDF upload (multipart)

```http
POST /api/agent1/analyze-syllabus
Content-Type: multipart/form-data
```

| Part | Required | Type |
|------|----------|------|
| `syllabusPdf` | Yes | PDF file (max 10 MB) |
| `courseName` | No | text |
| `semester` | No | text |
| `notes` | No | text |

**Example (curl)**

```bash
curl -s -X POST http://localhost:8080/api/agent1/analyze-syllabus \
  -F "syllabusPdf=@syllabus.pdf" \
  -F "courseName=B.Tech CSE" \
  -F "semester=4"
```

### Agent 1 response schema (200)

Top-level fields returned by the API:

- `subjects`, `units`, `topics`
- `importantConcepts`, `placementRelevantTopics`, `prerequisites`
- `difficultyLevel` — `BEGINNER` | `INTERMEDIATE` | `ADVANCED` | `MIXED`
- `estimatedLearningTime` — `{ totalWeeks, hoursPerWeek, totalHours, notes }`
- `weeklyStudyRoadmap` — array of `{ week, focus, topicsToCover, activities, milestones }`
- `topicPriority` — `{ topic, priority, rationale }`
- `interviewImportance` — `{ topic, importance, typicalQuestionTypes }`
- `learningRecommendations`

Pass this **entire JSON object** to Agent 2 as `syllabusAnalysis`.

---

## Agent 2 — Recommend projects

```http
POST /api/agent2/recommend-projects
Content-Type: application/json
```

**Request body**

```json
{
  "syllabusAnalysis": { "...": "full Agent 1 response object" },
  "studentInterests": "Web development, hackathons, open source",
  "preferredTechStack": "Java, Spring Boot, PostgreSQL, React"
}
```

| Field | Required |
|-------|----------|
| `syllabusAnalysis` | Yes — Agent 1 output |
| `studentInterests` | Yes — 3–2000 chars |
| `preferredTechStack` | Yes — 2–1000 chars |

**Success:** `200 OK`

```json
{
  "projects": [ /* exactly 5 items */ ],
  "mentorSummary": "string"
}
```

Each project includes: `projectName`, `problemStatement`, `difficulty`, `techStack`, `requiredSkills`, `architecture`, `databaseDesign`, `restApis`, `folderStructure`, `coreFeatures`, `advancedFeatures`, `learningOutcomes`, `resumeValue`, `placementRelevance`, `estimatedCompletionTime`.

---

## Integration flow (for app team)

```mermaid
sequenceDiagram
  participant App
  participant Agent1 as POST /api/agent1/analyze-syllabus
  participant Agent2 as POST /api/agent2/recommend-projects
  App->>Agent1: syllabus text or PDF
  Agent1-->>App: syllabusAnalysis JSON
  App->>Agent2: syllabusAnalysis + interests + stack
  Agent2-->>App: 5 projects + mentorSummary
```

1. User uploads syllabus or pastes text → call **Agent 1**.
2. Store `SyllabusAnalysisResponse` in your app state / DB.
3. Collect interests and tech stack → call **Agent 2** with the stored JSON.
4. Render `projects[]` in the UI.

Typical latency: **15–60 seconds** per call (Gemini). Show loading states and avoid duplicate submits.

---

## Error responses

All errors use:

```json
{
  "code": "ERROR_CODE",
  "message": "Human-readable detail",
  "timestamp": 1710000000000
}
```

| HTTP | code | When |
|------|------|------|
| 400 | `VALIDATION_ERROR` / `BAD_REQUEST` | Invalid input |
| 413 | `FILE_TOO_LARGE` | PDF too large |
| 422 | `INVALID_AI_RESPONSE` | Model JSON failed validation |
| 502 | `GEMINI_API_ERROR` | Gemini API / network / missing key |
| 500 | `INTERNAL_ERROR` | Unexpected server error |

---

## Build & test

```powershell
mvn clean package -DskipTests
java -jar target/careerbridge-ai-0.0.1-SNAPSHOT.jar
```

---

## GitHub / deployment

1. Create a repo; push this project (**without** secrets).
2. Set `GEMINI_API_KEY` in your host’s environment (Railway, Render, VM, etc.).
3. Expose port `8080` (or set `SERVER_PORT`).
4. Point the mobile/web app at `https://your-host/api/...`.

---

## Project structure

```
com.careerbridge
├── controller      # REST endpoints
├── service         # Agent orchestration
├── service.impl
├── dto.agent1 / dto.agent2
├── prompts         # Gemini prompt templates
├── client          # Gemini HTTP client
├── config
├── util
└── exception
```

---

## License

Hackathon / team use — adjust as needed for your organization.
