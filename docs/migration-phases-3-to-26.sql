-- ============================================================================
-- Non-destructive MySQL migration notes for additions after Phase 2.
-- Hibernate ddl-auto=update applies these automatically in local dev.
-- Do NOT execute blindly against production without taking a backup first.
-- ============================================================================

-- Phase 3: immediate JWT revocation on password change
ALTER TABLE users
    ADD COLUMN IF NOT EXISTS token_version INT NOT NULL DEFAULT 0;

-- Phase 4: self-assessment metadata on user_skills
ALTER TABLE user_skills
    ADD COLUMN IF NOT EXISTS proficiency VARCHAR(20) NULL,
    ADD COLUMN IF NOT EXISTS experience_months INT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS learning_status VARCHAR(20) NULL DEFAULT 'LEARNING',
    ADD COLUMN IF NOT EXISTS notes VARCHAR(500) NULL;

-- Phase 4: proficiency/confidence diffs on skill_progress_history
ALTER TABLE skill_progress_history
    ADD COLUMN IF NOT EXISTS previous_proficiency VARCHAR(20) NULL,
    ADD COLUMN IF NOT EXISTS new_proficiency VARCHAR(20) NULL,
    ADD COLUMN IF NOT EXISTS previous_confidence DECIMAL(5,2) NULL,
    ADD COLUMN IF NOT EXISTS new_confidence DECIMAL(5,2) NULL;

-- Phase 20: mentor/admin review metadata on skill_evidence
ALTER TABLE skill_evidence
    ADD COLUMN IF NOT EXISTS reviewer_id BIGINT NULL,
    ADD COLUMN IF NOT EXISTS review_remarks VARCHAR(500) NULL,
    ADD COLUMN IF NOT EXISTS verified_at DATETIME(6) NULL;

-- New tables created automatically by Hibernate (Phase 5, 16, 18):
--   - student_target_roles
--   - assessment_questions
--   - resume_analysis_records
