# 09 — Development Guidelines

These rules apply to every team member. Following them prevents 90% of integration bugs.

---

## API Layer Rules

**1. Never return JPA entities directly from controllers.**
Always convert to a DTO/Response class before returning.

```java
// WRONG
return studentRepository.findById(id);

// CORRECT
StudentEntity entity = studentRepository.findById(id).orElseThrow(...);
return new StudentResponse(entity);
```

**2. Always wrap responses in ApiResponse.**

```java
// WRONG
return ResponseEntity.ok(resumeResponse);

// CORRECT
return ResponseEntity.ok(ApiResponse.success("Resume reviewed", resumeResponse));
```

**3. Never put business logic in controllers.**
Controllers only receive requests, call services, and return responses.

**4. Never call Gemini from a controller.**
Gemini calls belong in service classes only.

---

## Service Layer Rules

**5. One service per feature.**
`ResumeService` handles only resume logic. It does not touch `InterviewEntity`.

**6. Services can call other services if needed.**
`DashboardService` can call `ResumeService`, `InterviewService`, etc.

**7. Always check if resource exists before operating on it.**

```java
ResumeEntity resume = resumeRepository.findByStudentId(studentId)
    .orElseThrow(() -> new ResourceNotFoundException("Resume not found for student: " + studentId));
```

**8. Check AI cache before calling Gemini.**

```java
String hash = aiCacheService.hashInput(promptInput);
Optional<AiOperationEntity> cached = aiCacheService.findByHash(hash);
if (cached.isPresent()) return cached.get().getOutputJson();
// else call Gemini and save result
```

---

## Repository Layer Rules

**9. Repositories only talk to the database.**
No business logic, no Gemini calls, no HTTP calls inside repositories.

**10. Use Spring Data JPA method naming where possible.**

```java
Optional<ResumeEntity> findByStudentId(UUID studentId);
List<ProjectEntity> findAllByStudentId(UUID studentId);
```

---

## Entity Rules

**11. Use UUID for all primary keys.**

```java
@Id
@GeneratedValue(strategy = GenerationType.UUID)
private UUID id;
```

**12. Use `@CreationTimestamp` and `@UpdateTimestamp` for audit fields.**

```java
@CreationTimestamp
private LocalDateTime createdAt;

@UpdateTimestamp
private LocalDateTime updatedAt;
```

**13. Use `@Column(columnDefinition = "jsonb")` for JSON fields.**

```java
@Column(columnDefinition = "jsonb")
private String skills;  // stored as JSON string, parsed in service layer
```

---

## Dependency Injection Rules

**14. Always use constructor injection. Never use field injection.**

```java
// WRONG
@Autowired
private ResumeRepository resumeRepository;

// CORRECT
private final ResumeRepository resumeRepository;

public ResumeService(ResumeRepository resumeRepository) {
    this.resumeRepository = resumeRepository;
}
```

With Lombok:
```java
@RequiredArgsConstructor
public class ResumeService {
    private final ResumeRepository resumeRepository;
    private final GeminiClient geminiClient;
}
```

---

## Logging Rules

**15. Never use `System.out.println()`. Always use SLF4J.**

```java
// WRONG
System.out.println("Resume reviewed: " + resumeId);

// CORRECT
private static final Logger log = LoggerFactory.getLogger(ResumeService.class);
log.info("Resume reviewed successfully for resumeId: {}", resumeId);
log.error("Gemini call failed for resumeId: {}", resumeId, exception);
```

---

## Validation Rules

**16. Always validate request bodies using `@Valid` and Bean Validation.**

```java
// Controller
public ResponseEntity<?> createStudent(@Valid @RequestBody CreateStudentRequest request) { ... }

// DTO
public class CreateStudentRequest {
    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    private String email;
}
```

---

## Resume Versioning Rules

**17. Never overwrite a resume. Always create a new version.**

```java
// WRONG
existingResume.setPdfPath(newPath);
resumeRepository.save(existingResume);

// CORRECT
ResumeVersionEntity newVersion = new ResumeVersionEntity();
newVersion.setResumeId(existingResume.getId());
newVersion.setVersion(existingResume.getCurrentVersion() + 1);
resumeVersionRepository.save(newVersion);

existingResume.setCurrentVersion(existingResume.getCurrentVersion() + 1);
resumeRepository.save(existingResume);
```

---

## Gemini Integration Rules

**18. Gemini must always return pure JSON. Enforce this in the prompt.**

Add to every prompt:
```
Return ONLY a JSON object. No markdown. No explanation. No code blocks.
```

**19. Always parse Gemini response defensively.**

```java
try {
    return objectMapper.readValue(geminiResponse, ResumeReviewResponse.class);
} catch (JsonProcessingException e) {
    log.error("Failed to parse Gemini response: {}", geminiResponse);
    throw new AiServiceException("AI returned invalid response format");
}
```

**20. Retry Gemini once on failure, then throw.**

```java
try {
    return geminiClient.call(prompt);
} catch (Exception e) {
    log.warn("Gemini call failed, retrying once...");
    try {
        Thread.sleep(1000);
        return geminiClient.call(prompt);
    } catch (Exception retryException) {
        throw new AiServiceException("AI service temporarily unavailable");
    }
}
```

---

## Frontend Rules

**21. Never hardcode API URLs. Use a central api/ folder.**

```javascript
// WRONG (in a component)
const res = await axios.post('http://localhost:8080/api/resumes/review', data);

// CORRECT (in resumeApi.js)
export const reviewResume = (studentId) =>
  axios.post('/api/resumes/review', { studentId });
```

**22. Always handle loading and error states in components.**

```jsx
const [loading, setLoading] = useState(false);
const [error, setError] = useState(null);
```

**23. Speech-to-text stays in the browser. Send only the transcript to the backend.**

---

## Git Rules

**24. Commit messages must be descriptive.**

```
// WRONG
git commit -m "fix"

// CORRECT
git commit -m "feat: add resume ATS scoring with Gemini integration"
git commit -m "fix: handle null academic profile in resume review"
```

**25. Never push directly to `main`. Always use your feature branch.**

**26. Pull from `main` before starting new work to avoid merge conflicts.**

---

## Security Rules

**27. Never commit API keys or passwords.**
Use `application.properties` (excluded from Git) or environment variables.

**28. Add `.gitignore` entries:**
```
application.properties
.env
/uploads/
*.pdf
```

**29. Never expose internal UUIDs unnecessarily in error messages.**
