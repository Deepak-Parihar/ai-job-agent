ALTER TABLE jobs ADD COLUMN experience_level VARCHAR(20);
ALTER TABLE jobs ADD COLUMN job_type VARCHAR(30) DEFAULT 'full-time';

CREATE INDEX idx_jobs_experience_level ON jobs(experience_level);
CREATE INDEX idx_jobs_remote_type ON jobs(remote_type);

UPDATE jobs SET experience_level = 'senior', job_type = 'full-time' WHERE external_id = 'seed-1';
UPDATE jobs SET experience_level = 'mid', job_type = 'full-time' WHERE external_id = 'seed-2';
UPDATE jobs SET experience_level = 'mid', job_type = 'full-time' WHERE external_id = 'seed-3';
UPDATE jobs SET experience_level = 'mid', job_type = 'full-time' WHERE external_id = 'seed-4';
UPDATE jobs SET experience_level = 'mid', job_type = 'full-time' WHERE external_id = 'seed-5';
UPDATE jobs SET experience_level = 'senior', job_type = 'full-time' WHERE external_id = 'seed-6';
UPDATE jobs SET experience_level = 'junior', job_type = 'full-time' WHERE external_id = 'seed-7';
UPDATE jobs SET experience_level = 'mid', job_type = 'full-time' WHERE external_id = 'seed-8';
