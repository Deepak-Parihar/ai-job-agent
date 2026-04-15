ALTER TABLE users ADD COLUMN experience_years INTEGER;
ALTER TABLE users ADD COLUMN experience_level VARCHAR(20);
ALTER TABLE users ADD COLUMN city VARCHAR(255);
ALTER TABLE users ADD COLUMN desired_salary_min INTEGER;
ALTER TABLE users ADD COLUMN desired_salary_max INTEGER;
ALTER TABLE users ADD COLUMN job_types JSONB DEFAULT '["full-time"]';
ALTER TABLE users ADD COLUMN summary TEXT;
ALTER TABLE users ADD COLUMN linkedin_url VARCHAR(500);
ALTER TABLE users ADD COLUMN github_url VARCHAR(500);

UPDATE users SET
    experience_years = 5,
    experience_level = 'senior',
    city = 'San Francisco, CA',
    desired_salary_min = 150000,
    desired_salary_max = 250000,
    summary = 'Experienced software engineer with expertise in Java, Spring Boot, React, and cloud technologies.'
WHERE email = 'user@jobagent.local';
