CREATE TABLE jobs (
    id              BIGSERIAL PRIMARY KEY,
    external_id     VARCHAR(255),
    source          VARCHAR(50),
    company         VARCHAR(255) NOT NULL,
    role            VARCHAR(255) NOT NULL,
    location        VARCHAR(255),
    remote_type     VARCHAR(20),
    description     TEXT,
    url             VARCHAR(2048),
    salary_min      INTEGER,
    salary_max      INTEGER,
    posted_date     DATE,
    scraped_at      TIMESTAMP DEFAULT NOW(),
    created_at      TIMESTAMP DEFAULT NOW(),
    UNIQUE(external_id, source)
);

CREATE INDEX idx_jobs_company ON jobs(company);
CREATE INDEX idx_jobs_role ON jobs(role);
CREATE INDEX idx_jobs_posted_date ON jobs(posted_date);
