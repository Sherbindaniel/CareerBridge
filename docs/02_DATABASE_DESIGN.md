# 02 — Database Design

## Design Philosophy

> The database stores **business entities**, not AI responses.

- Bad: `gemini_response` table
- Good: `resume_suggestion`, `interview_feedback`, `grammar_report`

Gemini is the engine. The database stores the results.

---

## Primary Key Strategy

All tables use **UUID** as primary key.

```sql
id UUID DEFAULT gen_random_uuid() PRIMARY KEY
```

Reasons:
- Safe to expose in URLs
- No sequential ID guessing
- Works across distributed systems

---

## All 12 Tables

---

### Table 1 — `student`

Owned by: All agents (read). No agent writes here except registration.

```
student
─────────────────────
id              UUID PK
name            VARCHAR(100)
email           VARCHAR(150) UNIQUE
phone           VARCHAR(15)
college         VARCHAR(200)
degree          VARCHAR(100)
branch          VARCHAR(100)
graduation_year INTEGER
target_role     VARCHAR(100)   ← e.g. "Backend Developer", "Full Stack Developer"
created_at      TIMESTAMP
updated_at      TIMESTAMP
```

`target_role` drives resume suggestions, interview questions, and expected keywords.

---

### Table 2 — `academic_profile`

Owned by: **Agent 1**

```
academic_profile
─────────────────────
id                UUID PK
student_id        UUID FK → student.id
semester          INTEGER
cgpa              DECIMAL(4,2)
placement_topics  JSONB        ← ["DBMS", "OS", "OOP"]
skills            JSONB        ← ["Java", "SQL", "Spring Boot"]
study_plan        JSONB        ← [{"topic": "DBMS", "priority": "HIGH"}]
created_at        TIMESTAMP
```

`placement_topics` and `skills` use PostgreSQL `jsonb` for flexible arrays.

---

### Table 3 — `projects`

Owned by: **Agent 2**

```
projects
─────────────────────
id           UUID PK
student_id   UUID FK → student.id
title        VARCHAR(200)
description  TEXT
tech_stack   JSONB        ← ["Spring Boot", "React", "PostgreSQL"]
github_url   VARCHAR(300)
difficulty   VARCHAR(20)  ← "Easy" | "Medium" | "Hard"
status       VARCHAR(20)  ← "Planned" | "In Progress" | "Completed"
created_at   TIMESTAMP
```

One student → many projects.

---

### Table 4 — `resume`

Owned by: **Agent 3**

```
resume
─────────────────────
id               UUID PK
student_id       UUID FK → student.id  UNIQUE  ← one resume per student
current_version  INTEGER DEFAULT 1
pdf_path         VARCHAR(500)
plain_text       TEXT                  ← extracted once, reused by all agents
resume_json      JSONB                 ← structured sections for AI
ats_score        INTEGER
created_at       TIMESTAMP
updated_at       TIMESTAMP
```

**Three representations stored:**
- `pdf_path` → for download
- `plain_text` → for AI text processing
- `resume_json` → for structured AI analysis

---

### Table 5 — `resume_version`

Owned by: **Agent 3**

```
resume_version
─────────────────────
id           UUID PK
resume_id    UUID FK → resume.id
version      INTEGER
pdf_path     VARCHAR(500)
plain_text   TEXT
resume_json  JSONB
created_at   TIMESTAMP
```

**Never overwrite. Always insert a new version.**

This is how Git works. If Gemini gives a bad suggestion, the student can roll back.

The student still "has one resume" — but the system keeps full history.

---

### Table 6 — `resume_suggestion`

Owned by: **Agent 3**

```
resume_suggestion
─────────────────────
id                 UUID PK
resume_version_id  UUID FK → resume_version.id
category           VARCHAR(50)   ← "Skills" | "Projects" | "Summary" | "Keywords"
severity           VARCHAR(20)   ← "HIGH" | "MEDIUM" | "LOW"
suggestion         TEXT
accepted           BOOLEAN DEFAULT NULL   ← NULL = pending, true = accepted, false = rejected
created_at         TIMESTAMP
```

Students can accept or reject each suggestion. Rejected suggestions are not applied.

---

### Table 7 — `interview_session`

Owned by: **Agent 5**

```
interview_session
─────────────────────
id                 UUID PK
student_id         UUID FK → student.id
resume_version_id  UUID FK → resume_version.id
mode               VARCHAR(20)   ← "Technical" | "HR" | "Mixed"
overall_score      INTEGER
grammar_score      INTEGER
technical_score    INTEGER
confidence_score   INTEGER
started_at         TIMESTAMP
ended_at           TIMESTAMP
```

One interview = one session.

---

### Table 8 — `interview_question`

Owned by: **Agent 4**

```
interview_question
─────────────────────
id                UUID PK
session_id        UUID FK → interview_session.id
question          TEXT
category          VARCHAR(50)    ← "Technical" | "Behavioral" | "HR"
difficulty        VARCHAR(20)    ← "Easy" | "Medium" | "Hard"
expected_keywords JSONB          ← ["Spring Boot", "IoC", "Beans"]
order_index       INTEGER        ← question sequence in session
created_at        TIMESTAMP
```

`expected_keywords` allows Agent 5 to score answers accurately by checking keyword coverage.

---

### Table 9 — `interview_answer`

Owned by: **Agent 4**

```
interview_answer
─────────────────────
id                  UUID PK
question_id         UUID FK → interview_question.id
audio_path          VARCHAR(500)   ← optional, if recording saved
transcript          TEXT           ← speech-to-text output
thinking_time_ms    INTEGER        ← time before student started speaking
answer_duration_ms  INTEGER        ← total speaking duration
speech_rate         INTEGER        ← words per minute
filler_count        INTEGER        ← count of "um", "uh", "like", etc.
created_at          TIMESTAMP
```

Audio stays in browser by default. `audio_path` is populated only if recording is saved.

---

### Table 10 — `interview_feedback`

Owned by: **Agent 4**

```
interview_feedback
─────────────────────
id               UUID PK
answer_id        UUID FK → interview_answer.id
grammar_score    INTEGER
fluency_score    INTEGER
vocabulary_score INTEGER
technical_score  INTEGER
corrected_answer TEXT
better_answer    TEXT
tips             JSONB    ← ["Speak slower", "Use technical terms"]
created_at       TIMESTAMP
```

---

### Table 11 — `confidence_report`

Owned by: **Agent 6**

```
confidence_report
─────────────────────
id               UUID PK
session_id       UUID FK → interview_session.id
eye_contact      INTEGER    ← 0–100 score
posture          INTEGER    ← 0–100 score
smile_score      INTEGER    ← 0–100 score
voice_confidence INTEGER    ← 0–100 score
emotion_summary  VARCHAR(100)  ← "Slightly Nervous" | "Confident" | "Anxious"
created_at       TIMESTAMP
```

---

### Table 12 — `ai_operation`

Optimization cache. Prevents duplicate Gemini API calls.

```
ai_operation
─────────────────────
id             UUID PK
operation_type VARCHAR(50)   ← "RESUME_REVIEW" | "QUESTION_GENERATION" | "ANSWER_FEEDBACK"
entity_type    VARCHAR(50)   ← "resume_version" | "interview_answer"
entity_id      UUID          ← FK to the relevant entity
prompt_hash    VARCHAR(64)   ← SHA-256 hash of the prompt input
model_name     VARCHAR(50)   ← "gemini-2.5-flash"
output_json    JSONB         ← cached Gemini response
created_at     TIMESTAMP
```

If the same input arrives again (same `prompt_hash`), return cached output instead of calling Gemini.

---

## Entity Relationships

```
student
  │
  ├── academic_profile (1:1)
  │
  ├── projects (1:N)
  │
  ├── resume (1:1)
  │     │
  │     └── resume_version (1:N)
  │           │
  │           └── resume_suggestion (1:N)
  │
  └── interview_session (1:N)
        │
        ├── interview_question (1:N)
        │     │
        │     └── interview_answer (1:1)
        │           │
        │           └── interview_feedback (1:1)
        │
        └── confidence_report (1:1)
```

---

## PostgreSQL-Specific Decisions

| Decision | Reason |
|----------|--------|
| `jsonb` for arrays | Flexible, indexable, no need for junction tables for simple lists |
| `UUID` primary keys | Safe to expose, no sequential guessing |
| `TEXT` for long content | No length limit for transcripts, resume text |
| `TIMESTAMP` without timezone | Consistent storage, handle timezone in application layer |
| Separate `resume_version` table | Enables rollback, history, and diff comparison |
| `prompt_hash` in `ai_operation` | Enables caching without storing full prompts |

---

## Indexes to Add

```sql
CREATE INDEX idx_projects_student_id ON projects(student_id);
CREATE INDEX idx_resume_student_id ON resume(student_id);
CREATE INDEX idx_resume_version_resume_id ON resume_version(resume_id);
CREATE INDEX idx_interview_session_student_id ON interview_session(student_id);
CREATE INDEX idx_interview_question_session_id ON interview_question(session_id);
CREATE INDEX idx_ai_operation_prompt_hash ON ai_operation(prompt_hash);
```
