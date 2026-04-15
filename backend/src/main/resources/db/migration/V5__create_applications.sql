CREATE TABLE applications (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL REFERENCES users(id),
    job_id              BIGINT NOT NULL REFERENCES jobs(id),
    resume_version_id   BIGINT REFERENCES resume_versions(id),
    status              VARCHAR(30) DEFAULT 'draft',
    applied_date        DATE,
    response_date       DATE,
    method              VARCHAR(20),
    notes               TEXT,
    created_at          TIMESTAMP DEFAULT NOW(),
    updated_at          TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_applications_user ON applications(user_id);
CREATE INDEX idx_applications_status ON applications(status);
