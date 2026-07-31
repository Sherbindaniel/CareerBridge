# 01 — System Architecture

## High-Level Architecture

```
React Frontend
      │
      ▼
Spring Boot Backend
      │
      ▼
PostgreSQL (Single Source of Truth)
      ▲
      │
┌─────┼──────┬──────┬──────┬──────┐
│     │      │      │      │      │
A1   A2     A3     A4     A5     A6
```

---

## Core Architectural Rule

> **Agents never communicate directly with each other.**

Every agent:
1. Reads from PostgreSQL
2. Processes data (calls Gemini if needed)
3. Writes results back to PostgreSQL
4. The next agent reads from PostgreSQL

This makes debugging simple and removes tight coupling between agents.

---

## Shared Database Model

```
                    PostgreSQL
                        ▲
                        │
         ──────── Shared Data Layer ────────
               ▲       ▲       ▲
            Agent1  Agent2  Agent3
                               │
                            Resume
                               │
                            Agent4
                               │
                            Agent5
                               │
                            Agent6
```

---

## Agent Data Ownership

| Agent | Owns (Can Write) | Cannot Write |
|-------|-----------------|--------------|
| Agent 1 | academic_profile, subjects, skills, placement_topics | resume, projects |
| Agent 2 | projects, architecture, tech_stack | resume, academic_profile |
| Agent 3 | resume, resume_version, resume_suggestion, ats_score | projects, academic_profile |
| Agent 4 | interview_question, interview_answer, interview_feedback | resume, projects |
| Agent 5 | interview_session, transcript, technical_score | resume, academic_profile |
| Agent 6 | confidence_report, emotion_summary | everything else |

**No two agents write to the same table for the same purpose.**

---

## Request Flow (Domain-Driven)

The frontend never calls `/agent3/resume`. Instead it calls domain APIs:

```
POST /resumes/review
        │
        ▼
ResumeController
        │
        ▼
ResumeService
        │
        ▼
GeminiClient
        │
        ▼
ResumeSuggestionRepository
        │
        ▼
PostgreSQL
```

---

## Complete Sequence Diagram

```
User          Frontend        Backend         PostgreSQL      Gemini
 │                │               │               │              │
 │  Upload PDF    │               │               │              │
 │──────────────▶│               │               │              │
 │               │  POST /resumes/upload          │              │
 │               │──────────────▶│               │              │
 │               │               │  Save PDF     │              │
 │               │               │──────────────▶│              │
 │               │               │  Extract text │              │
 │               │               │──────────────▶│              │
 │               │               │               │              │
 │  Click Review │               │               │              │
 │──────────────▶│               │               │              │
 │               │  POST /resumes/review          │              │
 │               │──────────────▶│               │              │
 │               │               │  Read resume  │              │
 │               │               │──────────────▶│              │
 │               │               │  Read skills  │              │
 │               │               │──────────────▶│              │
 │               │               │  Call Gemini  │              │
 │               │               │──────────────────────────────▶│
 │               │               │  JSON response│              │
 │               │               │◀──────────────────────────────│
 │               │               │  Save suggestions             │
 │               │               │──────────────▶│              │
 │               │  Suggestions  │               │              │
 │               │◀──────────────│               │              │
 │  Display UI   │               │               │              │
 │◀──────────────│               │               │              │
```

---

## Module Breakdown

| Module | Responsibility |
|--------|---------------|
| `student` | Profile creation, student data |
| `academic` | Syllabus analysis, study roadmap (Agent 1) |
| `project` | Project suggestions, architecture (Agent 2) |
| `resume` | Resume upload, versioning, ATS review (Agent 3) |
| `interview` | Questions, answers, feedback, evaluation (Agent 4 + 5) |
| `analytics` | Confidence report, emotion analysis (Agent 6) |
| `dashboard` | Aggregates all data into one response |
| `ai` | Gemini client, prompt builder, AI cache |
| `common` | Shared response wrapper, exceptions, utilities |

---

## Storage Strategy

| Data Type | Storage |
|-----------|---------|
| Resume PDF | Local filesystem (`/uploads/resumes/`) or S3 (future) |
| Audio recordings | Local filesystem (`/uploads/audio/`) or S3 (future) |
| Resume plain text | PostgreSQL (`plain_text` column) |
| Resume JSON | PostgreSQL (`resume_json` jsonb column) |
| AI outputs | PostgreSQL (`ai_operation` table with prompt hash cache) |
| Structured data | PostgreSQL relational tables |

---

## AI Caching Strategy

To avoid redundant Gemini calls:

```
Request arrives
      │
      ▼
Hash the prompt input
      │
      ▼
Check ai_operation table for matching prompt_hash
      │
   ┌──┴──┐
Found?   Not Found?
   │         │
Return    Call Gemini
cached    Save result
output    Return result
```

This prevents duplicate API calls for identical inputs.

---

## Dashboard Aggregation

Instead of the frontend calling 6 separate APIs:

```
GET /dashboard/{studentId}
        │
        ▼
DashboardService
        │
   ┌────┼────┬────┬────┐
   │    │    │    │    │
Student Resume Projects Interview Confidence
   │    │    │    │    │
   └────┴────┴────┴────┘
        │
        ▼
Single combined JSON response
```
