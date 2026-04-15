CREATE TABLE user_jobs (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id),
    job_id          BIGINT NOT NULL REFERENCES jobs(id),
    match_score     DECIMAL(5,2),
    match_reasons   JSONB DEFAULT '[]',
    status          VARCHAR(30) DEFAULT 'new',
    notes           TEXT,
    created_at      TIMESTAMP DEFAULT NOW(),
    updated_at      TIMESTAMP DEFAULT NOW(),
    UNIQUE(user_id, job_id)
);

CREATE INDEX idx_user_jobs_user ON user_jobs(user_id);
CREATE INDEX idx_user_jobs_score ON user_jobs(match_score DESC);
