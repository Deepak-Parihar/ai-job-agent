package com.jobagent.service;

import com.jobagent.model.Job;
import com.jobagent.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobScrapingService {

    private final JobRepository jobRepository;

    /**
     * Phase 1: Seeds the database with sample jobs for development.
     * Phase 2+: Will be replaced with actual Playwright-based scraping.
     */
    public int seedSampleJobs() {
        List<Job> sampleJobs = createSampleJobs();
        int added = 0;

        for (Job job : sampleJobs) {
            if (jobRepository.findByExternalIdAndSource(job.getExternalId(), job.getSource()).isEmpty()) {
                jobRepository.save(job);
                added++;
            }
        }

        log.info("Seeded {} new jobs (skipped {} duplicates)", added, sampleJobs.size() - added);
        return added;
    }

    private List<Job> createSampleJobs() {
        return List.of(
            buildJob("seed-1", "Google", "Senior Software Engineer", "Mountain View, CA", "remote",
                "We are looking for a Senior Software Engineer to join our Cloud team. " +
                "Requirements: 5+ years Java/Spring Boot, cloud platforms (GCP/AWS), microservices architecture, " +
                "REST API design, PostgreSQL, Docker/Kubernetes. Nice to have: AI/ML experience.",
                "https://careers.google.com/jobs/1", 180000, 250000, "senior", "full-time"),
            buildJob("seed-2", "Netflix", "Full Stack Developer", "Remote, US", "remote",
                "Join Netflix's content platform team. Build scalable React frontends and Java backends. " +
                "Requirements: React, TypeScript, Java, Spring Boot, microservices, AWS, CI/CD pipelines. " +
                "3+ years experience required.",
                "https://jobs.netflix.com/2", 160000, 220000, "mid", "full-time"),
            buildJob("seed-3", "Stripe", "Backend Engineer", "San Francisco, CA", "hybrid",
                "Build payment infrastructure used by millions of businesses. " +
                "Requirements: Strong Java or Ruby skills, distributed systems, API design, " +
                "database optimization, event-driven architecture. Financial domain experience a plus.",
                "https://stripe.com/jobs/3", 170000, 240000, "mid", "full-time"),
            buildJob("seed-4", "Spotify", "Data Platform Engineer", "New York, NY", "hybrid",
                "Join our data platform team building real-time data pipelines. " +
                "Requirements: Java/Scala, Apache Kafka, Spark, PostgreSQL, data modeling, " +
                "Python scripting, cloud infrastructure (GCP).",
                "https://spotify.com/jobs/4", 150000, 200000, "mid", "full-time"),
            buildJob("seed-5", "Shopify", "React Developer", "Remote, US", "remote",
                "Build merchant-facing tools with React and GraphQL. " +
                "Requirements: 3+ years React, TypeScript, REST/GraphQL APIs, state management, " +
                "responsive design, testing (Jest/Cypress). Ruby on Rails backend experience helpful.",
                "https://shopify.com/jobs/5", 140000, 190000, "mid", "full-time"),
            buildJob("seed-6", "Microsoft", "Cloud Solutions Architect", "Seattle, WA", "hybrid",
                "Design and implement Azure-based solutions for enterprise customers. " +
                "Requirements: 7+ years software development, cloud architecture (Azure/AWS), " +
                "Java/C#, Kubernetes, Terraform, system design.",
                "https://careers.microsoft.com/6", 175000, 260000, "senior", "full-time"),
            buildJob("seed-7", "Startup Co", "Junior Full Stack Developer", "Austin, TX", "onsite",
                "Early-stage startup seeking a hungry junior developer. " +
                "Requirements: Basic Java or Python, HTML/CSS/JavaScript, willingness to learn, " +
                "familiarity with Git. We will train you on Spring Boot and React.",
                "https://startupco.com/jobs/7", 70000, 95000, "junior", "full-time"),
            buildJob("seed-8", "Amazon", "Software Development Engineer II", "Arlington, VA", "onsite",
                "Build distributed systems at massive scale for AWS services. " +
                "Requirements: Java, distributed systems, system design, AWS services, " +
                "CI/CD, operational excellence mindset. 4+ years experience.",
                "https://amazon.jobs/8", 165000, 230000, "mid", "full-time"),
            buildJob("seed-9", "Meta", "Frontend Engineer", "Menlo Park, CA", "remote",
                "Build the next generation of social experiences. " +
                "Requirements: 4+ years React/JavaScript, performance optimization, GraphQL, " +
                "A/B testing, mobile-first design, TypeScript.",
                "https://metacareers.com/jobs/9", 170000, 240000, "mid", "full-time"),
            buildJob("seed-10", "Airbnb", "Senior Backend Engineer", "San Francisco, CA", "hybrid",
                "Scale our booking and payment infrastructure. " +
                "Requirements: 6+ years Java or Kotlin, microservices, Kubernetes, event-driven systems, " +
                "PostgreSQL, Redis, high-availability systems.",
                "https://airbnb.com/jobs/10", 190000, 270000, "senior", "full-time"),
            buildJob("seed-11", "Coinbase", "Blockchain Developer", "Remote, US", "remote",
                "Build decentralized financial infrastructure. " +
                "Requirements: Solidity, Web3.js, Ethereum, smart contracts, Java/Go, " +
                "distributed systems, cryptography fundamentals.",
                "https://coinbase.com/jobs/11", 200000, 300000, "senior", "full-time"),
            buildJob("seed-12", "Figma", "Product Engineer (Contract)", "San Francisco, CA", "hybrid",
                "Build collaborative design tools used by millions. " +
                "Requirements: TypeScript, React, WebGL, real-time collaboration, " +
                "Canvas API. 2+ years experience.",
                "https://figma.com/jobs/12", 80, 120, "mid", "contract")
        );
    }

    private Job buildJob(String externalId, String company, String role, String location,
                         String remoteType, String description, String url,
                         int salaryMin, int salaryMax, String experienceLevel, String jobType) {
        Job job = new Job();
        job.setExternalId(externalId);
        job.setSource("seed");
        job.setCompany(company);
        job.setRole(role);
        job.setLocation(location);
        job.setRemoteType(remoteType);
        job.setDescription(description);
        job.setUrl(url);
        job.setSalaryMin(salaryMin);
        job.setSalaryMax(salaryMax);
        job.setExperienceLevel(experienceLevel);
        job.setJobType(jobType);
        job.setPostedDate(LocalDate.now().minusDays((long) (Math.random() * 14)));
        job.setScrapedAt(LocalDateTime.now());
        job.setCreatedAt(LocalDateTime.now());
        return job;
    }
}
