# 00 — Project Overview

## Problem Statement

Average students struggle during campus placements — not always due to lack of technical knowledge, but due to:

- Fear and low confidence
- Weak English communication skills
- Zero personalized guidance
- Not knowing what projects to build
- Not knowing how to craft a strong resume
- Inability to face HR interviews without panicking

Traditional education provides a standard syllabus but fails to offer 1-on-1 mentoring. This gap leaves millions of capable students unemployed or underemployed.

---

## Vision

Build an **Autonomous Multi-Agent Ecosystem** that holds a student's hand from their academic syllabus all the way to their final job offer.

Instead of a static app, this is a dynamic ecosystem of **6 collaborating AI agents** with a lifelike **3D HR Avatar** for real-time interview practice.

---

## The 6 Core AI Agents

| # | Agent | Role |
|---|-------|------|
| 1 | Syllabus & Academic Analyzer | Scans college syllabus, identifies high-priority placement topics, generates a study roadmap |
| 2 | Project & Portfolio Mentor | Suggests real-world projects based on tech stack, provides step-by-step architecture guidance |
| 3 | Resume Recommendation Agent | Reviews uploaded resume, generates ATS score, suggests improvements based on target role |
| 4 | Spoken English & Communication Coach | Evaluates spoken answers, corrects grammar, improves vocabulary and fluency |
| 5 | 3D Avatar Interviewer | Lifelike HR/Tech interviewer that asks adaptive questions based on resume and answers |
| 6 | Confidence & Emotional Analytics | Analyzes live camera feed for eye contact, posture, emotion, and voice confidence |

---

## Complete User Lifecycle

```
Student Registration
        ↓
Profile Creation (name, college, branch, target role)
        ↓
Syllabus Upload → Agent 1 → Study Roadmap
        ↓
Agent 2 → Project Suggestions
        ↓
Resume Upload → Agent 3 → ATS Score + Suggestions
        ↓
Agent 4 → English Speaking Practice
        ↓
Agent 5 → Live Mock Interview (3D Avatar)
        ↓
Agent 6 → Confidence & Emotion Analysis (runs in background)
        ↓
Dashboard → Combined Performance Report
```

---

## Phase Flow

### Phase 1 — Preparation
- Student uploads syllabus
- Agent 1 extracts topics and generates study roadmap
- Agent 2 suggests projects based on tech stack
- Agent 3 reviews uploaded resume and generates suggestions

### Phase 2 — Training
- Agent 4 uses resume data to generate mock questions
- Student practices spoken English answers
- Grammar and fluency feedback provided in real-time

### Phase 3 — Execution
- Agent 5 starts live 3D video interview
- Adaptive questions based on previous answer quality

### Phase 4 — Analytics
- Agent 6 runs in background during interview
- Technical performance (Agent 5) + Confidence metrics (Agent 6) combined
- Comprehensive performance dashboard generated

---

## Key Design Decisions

- **Resume is reviewed, not generated** — more realistic and useful
- **Adaptive difficulty** — questions get harder or easier based on answer quality
- **Multiple target roles** — Java Developer, Backend Developer, Full Stack, Python Developer, etc.
- **Resume versioning** — every edit creates a new version (like Git), rollback is possible
- **Speech metrics stored** — thinking time, speech rate, filler count, answer duration
- **No direct agent-to-agent communication** — all agents read/write through PostgreSQL

---

## Future Scope

- Authentication (JWT)
- Email notifications
- Cloud storage (S3) for PDFs and audio
- RAG (Retrieval-Augmented Generation) for company-specific interview prep
- Job recommendation engine
- Vector search for resume matching
- Leaderboard and peer comparison
