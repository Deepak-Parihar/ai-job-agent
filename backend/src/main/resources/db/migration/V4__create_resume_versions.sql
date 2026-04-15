CREATE TABLE resume_versions (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id),
    job_id          BIGINT REFERENCES jobs(id),
    label           VARCHAR(255),
    latex_content   TEXT NOT NULL,
    pdf_path        VARCHAR(500),
    ats_score       DECIMAL(5,2),
    created_at      TIMESTAMP DEFAULT NOW()
);
