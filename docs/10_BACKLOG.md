# 10 — Backlog

## Current Sprint (Hackathon Phase)

### ✅ Completed
- [x] Project architecture design
- [x] Database schema design (12 tables)
- [x] JSON contracts for all 6 agents
- [x] API endpoint design
- [x] Prompt templates for all agents
- [x] Documentation setup

---

### 🔄 In Progress

#### Member 1 (Agent 1 + 2)
- [ ] Spring Boot project setup
- [ ] PostgreSQL connection and JPA configuration
- [ ] `student` entity and CRUD
- [ ] `academic_profile` entity
- [ ] PDF text extraction (PDFBox)
- [ ] Agent 1: Gemini syllabus analysis
- [ ] `projects` entity
- [ ] Agent 2: Gemini project suggestion

#### Member 2 (Agent 3 + 4)
- [ ] `resume`, `resume_version`, `resume_suggestion` entities
- [ ] Resume PDF upload endpoint
- [ ] PDF-to-text + PDF-to-JSON extraction
- [ ] Agent 3: Gemini resume review
- [ ] ATS score storage
- [ ] Suggestion accept/reject endpoint
- [ ] `interview_session`, `interview_question`, `interview_answer`, `interview_feedback` entities
- [ ] Start interview session endpoint
- [ ] Agent 4: Gemini question generation
- [ ] Submit answer endpoint
- [ ] Agent 4: Gemini answer evaluation
- [ ] Adaptive difficulty logic

#### Member 3 (Agent 5 + 6 + Frontend)
- [ ] React project setup with Tailwind
- [ ] Sidebar progress tracker component
- [ ] Onboarding page (student registration)
- [ ] Syllabus upload page
- [ ] Resume upload + suggestions page
- [ ] Web Speech API integration (SpeechInput component)
- [ ] Interview page with question/answer flow
- [ ] MediaPipe webcam integration (Agent 6)
- [ ] Agent 5: session evaluation endpoint
- [ ] Confidence report submission
- [ ] Dashboard page

---

### 📋 Todo (Next)

- [ ] `ai_operation` cache table and service
- [ ] `GET /dashboard/{studentId}` aggregator endpoint
- [ ] Error handling and GlobalExceptionHandler
- [ ] CORS configuration for React ↔ Spring Boot
- [ ] End-to-end flow testing (syllabus → resume → interview → dashboard)
- [ ] UI polish and responsive design
- [ ] Demo data seeding script

---

## Known Issues / Risks

| Issue | Risk Level | Mitigation |
|-------|-----------|------------|
| Gemini API rate limits during demo | High | Cache responses, use mock data as fallback |
| Web Speech API accuracy for non-native English | Medium | Show transcript to user for correction before submitting |
| PDF text extraction quality varies | Medium | Test with multiple resume formats, handle extraction failures gracefully |
| MediaPipe performance on low-end laptops | Medium | Make Agent 6 optional, don't block interview if webcam fails |
| HeyGen/D-ID API cost | High | Use free tier, have static avatar fallback |

---

## Future Features (Post-Hackathon)

### Authentication
- [ ] JWT-based login/signup
- [ ] Google OAuth integration
- [ ] Session management

### Storage
- [ ] AWS S3 for PDF and audio file storage
- [ ] CloudFront CDN for avatar videos

### AI Improvements
- [ ] RAG (Retrieval-Augmented Generation) for company-specific interview prep
- [ ] Fine-tuned model for Indian English accent evaluation
- [ ] Resume comparison against job descriptions (JD matching)

### Platform Features
- [ ] Job recommendation engine based on resume and skills
- [ ] Peer comparison and leaderboard
- [ ] Email notifications for practice reminders
- [ ] Progress analytics over time (improvement tracking)
- [ ] Multiple resume support (one per target role)
- [ ] Interview recording playback
- [ ] Mock group discussion feature

### Technical Improvements
- [ ] Docker containerization
- [ ] CI/CD pipeline (GitHub Actions)
- [ ] API rate limiting
- [ ] Horizontal scaling with load balancer
- [ ] Vector search for resume-to-job matching

---

## Team Notes

- Standardized JSON contracts are in `04_JSON_CONTRACTS.md` — agree on these before coding
- All Gemini prompts are in `06_AI_PROMPTS.md` — do not hardcode prompts in Java
- Database schema is in `02_DATABASE_DESIGN.md` — do not create tables not listed there without team discussion
- Push to your own branch (`member-1-branch`, `member-2-branch`, `member-3-branch`)
- Merge to `main` only after testing your endpoints with Postman
