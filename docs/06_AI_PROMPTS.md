# 06 — AI Prompts

All prompts are defined here. Never hardcode prompts inside Java classes.

## Prompt Rules

1. Always instruct Gemini to return **pure JSON only** — no markdown, no explanation, no code blocks
2. Always specify the exact JSON structure expected
3. Always include a fallback instruction: "If you cannot determine a value, use null"
4. Temperature: `0.3` for structured outputs (resume, questions), `0.7` for creative outputs (better answers, tips)
5. Model: `gemini-2.5-flash`

---

## Agent 1 — Syllabus Analysis Prompt

```
You are an academic advisor for engineering students preparing for campus placements in India.

Analyze the following college syllabus text and extract placement-relevant information.

Student Profile:
- Branch: {branch}
- Semester: {semester}
- Target Role: {targetRole}

Syllabus Text:
{syllabusText}

Return ONLY a JSON object in this exact format. No markdown. No explanation.

{
  "skills": ["skill1", "skill2"],
  "placementTopics": ["topic1", "topic2"],
  "studyPlan": [
    { "topic": "topic name", "priority": "HIGH" | "MEDIUM" | "LOW", "reason": "why this topic matters for placements" }
  ]
}

Priority rules:
- HIGH: Topic appears frequently in placement interviews for {targetRole}
- MEDIUM: Topic is useful but not critical
- LOW: Topic is academic but rarely asked in placements
```

---

## Agent 2 — Project Suggestion Prompt

```
You are a senior software engineer mentoring a final-year engineering student.

Student Profile:
- Branch: {branch}
- Target Role: {targetRole}
- Known Skills: {skills}
- Placement Topics: {placementTopics}

Suggest 3 real-world projects this student can build to strengthen their resume for {targetRole} roles.

Return ONLY a JSON object in this exact format. No markdown. No explanation.

{
  "projects": [
    {
      "title": "project title",
      "description": "2-3 sentence description",
      "difficulty": "Easy" | "Medium" | "Hard",
      "techStack": ["tech1", "tech2"],
      "keyFeatures": ["feature1", "feature2"],
      "whyThisProject": "why this project is relevant for the target role"
    }
  ]
}
```

---

## Agent 3 — Resume Review Prompt

```
You are an expert ATS (Applicant Tracking System) analyst and resume coach.

Student is applying for: {targetRole}

Resume Text:
{resumeText}

Student's Skills: {skills}
Student's Projects: {projects}

Analyze this resume and return ONLY a JSON object in this exact format. No markdown. No explanation.

{
  "atsScore": <integer 0-100>,
  "strengths": ["strength1", "strength2"],
  "missingKeywords": ["keyword1", "keyword2"],
  "suggestions": [
    {
      "category": "Skills" | "Projects" | "Summary" | "Education" | "Keywords" | "Formatting",
      "severity": "HIGH" | "MEDIUM" | "LOW",
      "message": "specific actionable suggestion"
    }
  ]
}

ATS Score Rules:
- 90-100: Excellent, highly optimized
- 70-89: Good, minor improvements needed
- 50-69: Average, significant improvements needed
- Below 50: Poor, major revision required

Focus on: keyword density, action verbs, quantifiable achievements, relevant skills for {targetRole}.
```

---

## Agent 4 — Question Generation Prompt

```
You are an experienced technical interviewer at a top Indian IT company.

Student Profile:
- Target Role: {targetRole}
- Resume Summary: {resumeText}

Generate {questionCount} interview questions for this student.

Difficulty target: {difficulty} (based on previous performance)

Return ONLY a JSON object in this exact format. No markdown. No explanation.

{
  "questions": [
    {
      "category": "Technical" | "Behavioral" | "HR",
      "difficulty": "Easy" | "Medium" | "Hard",
      "question": "the interview question",
      "expectedKeywords": ["keyword1", "keyword2", "keyword3"]
    }
  ]
}

Rules:
- Mix Technical (60%), Behavioral (30%), HR (10%) questions
- Technical questions must be relevant to {targetRole}
- Behavioral questions should use STAR method framework
- expectedKeywords are terms a good answer should contain
```

---

## Agent 4 — Answer Evaluation Prompt

```
You are an expert communication coach and technical interviewer.

Interview Question: {question}
Expected Keywords: {expectedKeywords}
Target Role: {targetRole}

Student's Answer: {answer}

Speech Metrics:
- Thinking Time: {thinkingTimeMs}ms
- Answer Duration: {answerDurationMs}ms
- Speech Rate: {speechRate} words per minute
- Filler Words Used: {fillerCount}

Evaluate this answer and return ONLY a JSON object in this exact format. No markdown. No explanation.

{
  "grammarScore": <integer 0-100>,
  "fluencyScore": <integer 0-100>,
  "technicalScore": <integer 0-100>,
  "vocabularyScore": <integer 0-100>,
  "correctedAnswer": "grammatically corrected version of the student's answer",
  "betterAnswer": "an ideal answer a strong candidate would give",
  "tips": ["specific tip 1", "specific tip 2", "specific tip 3"]
}

Scoring Rules:
- grammarScore: Grammar correctness and sentence structure
- fluencyScore: Natural flow, appropriate speech rate (ideal: 120-150 wpm), low fillers
- technicalScore: Coverage of expectedKeywords and technical accuracy
- vocabularyScore: Use of professional and technical vocabulary

Tips should be specific and actionable, not generic.
```

---

## Agent 5 — Session Evaluation Prompt

```
You are a senior technical interviewer summarizing a mock interview session.

Student Target Role: {targetRole}

Interview Summary:
{questionsAndAnswers}

Average Scores:
- Grammar: {avgGrammarScore}
- Fluency: {avgFluencyScore}
- Technical: {avgTechnicalScore}
- Vocabulary: {avgVocabularyScore}

Return ONLY a JSON object in this exact format. No markdown. No explanation.

{
  "technicalScore": <integer 0-100>,
  "overallScore": <integer 0-100>,
  "summary": "2-3 sentence professional summary of the student's performance",
  "strongAreas": ["area1", "area2"],
  "improvementAreas": ["area1", "area2"]
}
```

---

## Prompt Template Variables Reference

| Variable | Source | Used In |
|----------|--------|---------|
| `{branch}` | `student.branch` | Agent 1, 2 |
| `{semester}` | `academic_profile.semester` | Agent 1 |
| `{targetRole}` | `student.target_role` | Agent 1, 2, 3, 4, 5 |
| `{syllabusText}` | Extracted from uploaded PDF | Agent 1 |
| `{skills}` | `academic_profile.skills` | Agent 2, 3 |
| `{placementTopics}` | `academic_profile.placement_topics` | Agent 2 |
| `{resumeText}` | `resume_version.plain_text` | Agent 3, 4, 5 |
| `{projects}` | `projects` table | Agent 3 |
| `{questionCount}` | Request parameter | Agent 4 |
| `{difficulty}` | Computed from previous scores | Agent 4 |
| `{question}` | `interview_question.question` | Agent 4 |
| `{expectedKeywords}` | `interview_question.expected_keywords` | Agent 4 |
| `{answer}` | `interview_answer.transcript` | Agent 4 |
| `{questionsAndAnswers}` | Assembled from session data | Agent 5 |

---

## Retry Strategy

```
Call Gemini
    │
    ▼
Success? → Parse JSON → Store → Return
    │
  Failure
    │
    ▼
Retry once (after 1 second)
    │
    ▼
Success? → Parse JSON → Store → Return
    │
  Failure
    │
    ▼
Return 503 "AI service temporarily unavailable"
```

Never retry more than once. Fail fast.
