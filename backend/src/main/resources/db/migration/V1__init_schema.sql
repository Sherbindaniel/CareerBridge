-- CareerBridge AI - Initial Schema
-- V1__init_schema.sql

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ─────────────────────────────────────────
-- Table 1: student
-- ─────────────────────────────────────────
CREATE TABLE student (
    id              UUID        DEFAULT gen_random_uuid() PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    phone           VARCHAR(15),
    college         VARCHAR(200),
    degree          VARCHAR(100),
    branch          VARCHAR(100),
    graduation_year INTEGER,
    target_role     VARCHAR(100),
    created_at      TIMESTAMP   NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP   NOT NULL DEFAULT NOW()
);

-- ─────────────────────────────────────────
-- Table 2: academic_profile (Agent 1)
-- ─────────────────────────────────────────
CREATE TABLE academic_profile (
    id                UUID    DEFAULT gen_random_uuid() PRIMARY KEY,
    student_id        UUID    NOT NULL UNIQUE REFERENCES student(id) ON DELETE CASCADE,
    semester          INTEGER,
    cgpa              DECIMAL(4, 2),
    placement_topics  JSONB,
    skills            JSONB,
    study_plan        JSONB,
    created_at        TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ─────────────────────────────────────────
-- Table 3: projects (Agent 2)
-- ─────────────────────────────────────────
CREATE TABLE projects (
    id          UUID        DEFAULT gen_random_uuid() PRIMARY KEY,
    student_id  UUID        NOT NULL REFERENCES student(id) ON DELETE CASCADE,
    title       VARCHAR(200) NOT NULL,
    description TEXT,
    tech_stack  JSONB,
    github_url  VARCHAR(300),
    difficulty  VARCHAR(20) CHECK (difficulty IN ('Easy', 'Medium', 'Hard')),
    status      VARCHAR(20) CHECK (status IN ('Planned', 'In Progress', 'Completed')),
    created_at  TIMESTAMP   NOT NULL DEFAULT NOW()
);

-- ─────────────────────────────────────────
-- Table 4: resume (Agent 3)
-- ─────────────────────────────────────────
CREATE TABLE resume (
    id              UUID    DEFAULT gen_random_uuid() PRIMARY KEY,
    student_id      UUID    NOT NULL UNIQUE REFERENCES student(id) ON DELETE CASCADE,
    current_version INTEGER NOT NULL DEFAULT 1,
    pdf_path        VARCHAR(500),
    plain_text      TEXT,
    resume_json     JSONB,
    ats_score       INTEGER CHECK (ats_score BETWEEN 0 AND 100),
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ─────────────────────────────────────────
-- Table 5: resume_version (Agent 3)
-- ─────────────────────────────────────────
CREATE TABLE resume_version (
    id          UUID    DEFAULT gen_random_uuid() PRIMARY KEY,
    resume_id   UUID    NOT NULL REFERENCES resume(id) ON DELETE CASCADE,
    version     INTEGER NOT NULL,
    pdf_path    VARCHAR(500),
    plain_text  TEXT,
    resume_json JSONB,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (resume_id, version)
);

-- ─────────────────────────────────────────
-- Table 6: resume_suggestion (Agent 3)
-- ─────────────────────────────────────────
CREATE TABLE resume_suggestion (
    id                UUID    DEFAULT gen_random_uuid() PRIMARY KEY,
    resume_version_id UUID    NOT NULL REFERENCES resume_version(id) ON DELETE CASCADE,
    category          VARCHAR(50) CHECK (category IN ('Skills', 'Projects', 'Summary', 'Education', 'Keywords', 'Formatting')),
    severity          VARCHAR(20) CHECK (severity IN ('HIGH', 'MEDIUM', 'LOW')),
    suggestion        TEXT,
    accepted          BOOLEAN DEFAULT NULL,
    created_at        TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ─────────────────────────────────────────
-- Table 7: interview_session (Agent 5)
-- ─────────────────────────────────────────
CREATE TABLE interview_session (
    id                 UUID    DEFAULT gen_random_uuid() PRIMARY KEY,
    student_id         UUID    NOT NULL REFERENCES student(id) ON DELETE CASCADE,
    resume_version_id  UUID    REFERENCES resume_version(id),
    mode               VARCHAR(20) CHECK (mode IN ('Technical', 'HR', 'Mixed')),
    overall_score      INTEGER CHECK (overall_score BETWEEN 0 AND 100),
    grammar_score      INTEGER CHECK (grammar_score BETWEEN 0 AND 100),
    technical_score    INTEGER CHECK (technical_score BETWEEN 0 AND 100),
    confidence_score   INTEGER CHECK (confidence_score BETWEEN 0 AND 100),
    started_at         TIMESTAMP,
    ended_at           TIMESTAMP
);

-- ─────────────────────────────────────────
-- Table 8: interview_question (Agent 4)
-- ─────────────────────────────────────────
CREATE TABLE interview_question (
    id                UUID    DEFAULT gen_random_uuid() PRIMARY KEY,
    session_id        UUID    NOT NULL REFERENCES interview_session(id) ON DELETE CASCADE,
    question          TEXT    NOT NULL,
    category          VARCHAR(50) CHECK (category IN ('Technical', 'Behavioral', 'HR')),
    difficulty        VARCHAR(20) CHECK (difficulty IN ('Easy', 'Medium', 'Hard')),
    expected_keywords JSONB,
    order_index       INTEGER,
    created_at        TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ─────────────────────────────────────────
-- Table 9: interview_answer (Agent 4)
-- ─────────────────────────────────────────
CREATE TABLE interview_answer (
    id                 UUID    DEFAULT gen_random_uuid() PRIMARY KEY,
    question_id        UUID    NOT NULL UNIQUE REFERENCES interview_question(id) ON DELETE CASCADE,
    audio_path         VARCHAR(500),
    transcript         TEXT,
    thinking_time_ms   INTEGER,
    answer_duration_ms INTEGER,
    speech_rate        INTEGER,
    filler_count       INTEGER,
    created_at         TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ─────────────────────────────────────────
-- Table 10: interview_feedback (Agent 4)
-- ─────────────────────────────────────────
CREATE TABLE interview_feedback (
    id               UUID    DEFAULT gen_random_uuid() PRIMARY KEY,
    answer_id        UUID    NOT NULL UNIQUE REFERENCES interview_answer(id) ON DELETE CASCADE,
    grammar_score    INTEGER CHECK (grammar_score BETWEEN 0 AND 100),
    fluency_score    INTEGER CHECK (fluency_score BETWEEN 0 AND 100),
    vocabulary_score INTEGER CHECK (vocabulary_score BETWEEN 0 AND 100),
    technical_score  INTEGER CHECK (technical_score BETWEEN 0 AND 100),
    corrected_answer TEXT,
    better_answer    TEXT,
    tips             JSONB,
    created_at       TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ─────────────────────────────────────────
-- Table 11: confidence_report (Agent 6)
-- ─────────────────────────────────────────
CREATE TABLE confidence_report (
    id               UUID    DEFAULT gen_random_uuid() PRIMARY KEY,
    session_id       UUID    NOT NULL UNIQUE REFERENCES interview_session(id) ON DELETE CASCADE,
    eye_contact      INTEGER CHECK (eye_contact BETWEEN 0 AND 100),
    posture          INTEGER CHECK (posture BETWEEN 0 AND 100),
    smile_score      INTEGER CHECK (smile_score BETWEEN 0 AND 100),
    voice_confidence INTEGER CHECK (voice_confidence BETWEEN 0 AND 100),
    emotion_summary  VARCHAR(100),
    created_at       TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ─────────────────────────────────────────
-- Table 12: ai_operation (cache)
-- ─────────────────────────────────────────
CREATE TABLE ai_operation (
    id             UUID    DEFAULT gen_random_uuid() PRIMARY KEY,
    operation_type VARCHAR(50) NOT NULL,
    entity_type    VARCHAR(50),
    entity_id      UUID,
    prompt_hash    VARCHAR(64) NOT NULL,
    model_name     VARCHAR(50),
    output_json    JSONB   NOT NULL,
    created_at     TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ─────────────────────────────────────────
-- Indexes
-- ─────────────────────────────────────────
CREATE INDEX idx_projects_student_id           ON projects(student_id);
CREATE INDEX idx_resume_student_id             ON resume(student_id);
CREATE INDEX idx_resume_version_resume_id      ON resume_version(resume_id);
CREATE INDEX idx_resume_suggestion_version_id  ON resume_suggestion(resume_version_id);
CREATE INDEX idx_interview_session_student_id  ON interview_session(student_id);
CREATE INDEX idx_interview_question_session_id ON interview_question(session_id);
CREATE INDEX idx_ai_operation_prompt_hash      ON ai_operation(prompt_hash);
