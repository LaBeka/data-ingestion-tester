-- video job table for downloads & uploads
CREATE TABLE IF NOT EXISTS video_job (
    id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source             VARCHAR(16) NOT NULL,                  -- UPLOAD | DOWNLOAD
    status             VARCHAR(16) NOT NULL,                  -- PENDING | PROCESSING | DONE | FAILED
    file_name          TEXT,
    bucket             TEXT NOT NULL,
    object_key         TEXT NOT NULL,                         -- s3 object key (path)
    language_detected  TEXT,
    transcript_json    JSONB,                                 -- optional: list of segments
    transcript_text    TEXT,                                  -- full plain transcript
    summary_sv         TEXT,                                  -- Swedish
    summary_en         TEXT,                                  -- English
    error_message      TEXT,
    created_at         TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMP NOT NULL DEFAULT NOW()
    );

CREATE INDEX IF NOT EXISTS idx_video_job_status ON video_job(status);
CREATE INDEX IF NOT EXISTS idx_video_job_created_at ON video_job(created_at);
