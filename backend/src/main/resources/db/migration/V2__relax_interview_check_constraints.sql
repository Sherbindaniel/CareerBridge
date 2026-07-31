-- Migration V2: Relax restrictive check constraints on interview_session mode and interview_question category
ALTER TABLE interview_session DROP CONSTRAINT IF EXISTS interview_session_mode_check;
ALTER TABLE interview_question DROP CONSTRAINT IF EXISTS interview_question_category_check;
