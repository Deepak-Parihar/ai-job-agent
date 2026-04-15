UPDATE users SET preferences = '{
  "roles": ["Software Engineer", "Full Stack Developer", "Backend Engineer"],
  "locations": ["Remote", "San Francisco, CA", "New York, NY"],
  "skills": ["Java", "Spring Boot", "React", "PostgreSQL", "Docker", "REST API", "microservices"]
}'::jsonb WHERE email = 'user@jobagent.local';
