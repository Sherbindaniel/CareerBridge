# 07 — Tech Stack

## Frontend

| Technology | Version | Purpose |
|------------|---------|---------|
| React | 18+ | UI framework |
| React Hooks | Built-in | State management (`useState`, `useEffect`, `useContext`) |
| React Context API | Built-in | Global state (student session, resume data) |
| Tailwind CSS | 3+ | Styling |
| Axios | Latest | HTTP client for API calls |
| Web Speech API | Browser native | Speech-to-text for interview answers |
| MediaPipe | Latest | Browser-based facial landmark and emotion detection (Agent 6) |
| React Router | 6+ | Page navigation |

---

## Backend

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 21 | Language |
| Spring Boot | 3.x | Backend framework |
| Spring Web | Built-in | REST controllers |
| Spring Data JPA | Built-in | Database ORM |
| Spring Validation | Built-in | Request body validation |
| Lombok | Latest | Reduce boilerplate (getters, setters, builders) |
| Jackson | Built-in | JSON serialization/deserialization |
| Apache PDFBox | 3.x | PDF text extraction |
| SLF4J + Logback | Built-in | Logging |
| Maven | 3.x | Build tool and dependency management |

---

## Database

| Technology | Version | Purpose |
|------------|---------|---------|
| PostgreSQL | 15+ | Primary relational database |
| `jsonb` type | Built-in | Flexible JSON storage for arrays and AI outputs |
| UUID extension | Built-in | `gen_random_uuid()` for primary keys |

---

## AI & External APIs

| Service | Purpose |
|---------|---------|
| Google Gemini 2.5 Flash | All AI analysis (resume review, question generation, answer evaluation) |
| HeyGen API or D-ID API | 3D avatar video generation (Agent 5, Member 3) |
| Web Speech API | Browser-native speech-to-text (no external API needed) |

---

## Development Tools

| Tool | Purpose |
|------|---------|
| Git | Version control |
| GitHub | Remote repository, branch management |
| IntelliJ IDEA / VS Code | IDE |
| Postman | API testing |
| pgAdmin or DBeaver | PostgreSQL GUI |
| Docker | Future: containerization |

---

## Key Library Decisions

### Why PDFBox over iText?
- PDFBox is Apache-licensed (free, no restrictions)
- Simple API for text extraction
- Sufficient for our use case

### Why Spring Data JPA over plain JDBC?
- Reduces boilerplate for CRUD operations
- Native query support when needed
- Easy relationship mapping

### Why Gemini 2.5 Flash over GPT-4?
- Free tier available for hackathon
- Fast response time
- Good JSON output quality with proper prompting

### Why Web Speech API over Whisper?
- No API cost
- Real-time transcription in browser
- No audio upload needed
- Sufficient accuracy for English practice

### Why React Context over Redux?
- Simpler setup for hackathon scope
- Sufficient for passing student/session data between components
- No extra dependencies

---

## Environment Variables

```properties
# application.properties

# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/careerbridge
spring.datasource.username=postgres
spring.datasource.password=<your_password>
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# Gemini
gemini.api.key=<your_gemini_api_key>
gemini.model=gemini-2.5-flash
gemini.temperature=0.3

# File Upload
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
upload.path=/uploads

# Server
server.port=8080
```

Never commit actual API keys. Use environment variables or `.env` files excluded from Git.
