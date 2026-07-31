# CareerBridge AI — Documentation

This folder contains the complete software architecture, API contracts, database schema, AI prompt specifications, and development guidelines for the CareerBridge AI project.

Every team member and AI coding assistant (Amazon Q, GitHub Copilot, Claude Code, Cursor, etc.) **must read these documents before writing any code.**

These documents are the **single source of truth** for the project.

---

## Document Index

| File | Contents |
|------|----------|
| `00_PROJECT_OVERVIEW.md` | Problem statement, vision, user flow, features |
| `01_SYSTEM_ARCHITECTURE.md` | Architecture, agent flow, data flow, sequence diagrams |
| `02_DATABASE_DESIGN.md` | All 12 tables, ER relationships, PostgreSQL decisions |
| `03_AGENT_SPECIFICATION.md` | Per-agent responsibilities, ownership, dependencies |
| `04_JSON_CONTRACTS.md` | All DTOs and JSON payloads exchanged between agents/APIs |
| `05_API_DESIGN.md` | Every endpoint with request, response, and error details |
| `06_AI_PROMPTS.md` | Gemini prompt templates for all agents |
| `07_TECH_STACK.md` | All technologies, libraries, and tools used |
| `08_FOLDER_STRUCTURE.md` | Backend package layout and naming conventions |
| `09_DEVELOPMENT_GUIDELINES.md` | Coding rules every team member must follow |
| `10_BACKLOG.md` | Sprint tasks, in-progress items, future scope |

---

## Team Ownership

| Member | Agents | Scope |
|--------|--------|-------|
| Member 1 | Agent 1 (Syllabus Analyzer), Agent 2 (Project Mentor) | Text processing, JSON generation, study roadmap |
| Member 2 | Agent 3 (Resume Builder), Agent 4 (Spoken English Coach) | Resume review, ATS scoring, speech evaluation |
| Member 3 | Agent 5 (3D Avatar Interviewer), Agent 6 (Confidence Analytics) | Frontend, webcam analytics, avatar integration |
