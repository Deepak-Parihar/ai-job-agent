package com.jobagent.service;

import com.jobagent.dto.JobDTO;
import com.jobagent.dto.MatchResultDTO;
import com.jobagent.model.Job;
import com.jobagent.model.User;
import com.jobagent.model.UserJob;
import com.jobagent.repository.JobRepository;
import com.jobagent.repository.UserJobRepository;
import com.jobagent.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobMatchService {

    private static final Map<String, Integer> LEVEL_RANK = Map.of(
            "junior", 1, "mid", 2, "senior", 3, "lead", 4, "principal", 5
    );

    private final JobRepository jobRepository;
    private final UserJobRepository userJobRepository;
    private final UserRepository userRepository;

    @Transactional
    public int scoreBatch(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        List<Job> allJobs = jobRepository.findAll();
        int scored = 0;

        for (Job job : allJobs) {
            if (userJobRepository.findByUserIdAndJobId(userId, job.getId()).isEmpty()) {
                UserJob userJob = scoreJob(user, job);
                userJobRepository.save(userJob);
                scored++;
            }
        }

        log.info("Scored {} jobs for user {}", scored, userId);
        return scored;
    }

    @Transactional
    public int rescoreAll(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        List<Job> allJobs = jobRepository.findAll();
        int rescored = 0;

        for (Job job : allJobs) {
            UserJob scored = scoreJob(user, job);
            var existing = userJobRepository.findByUserIdAndJobId(userId, job.getId());
            if (existing.isPresent()) {
                UserJob uj = existing.get();
                uj.setMatchScore(scored.getMatchScore());
                uj.setMatchReasons(scored.getMatchReasons());
                uj.setUpdatedAt(LocalDateTime.now());
                userJobRepository.save(uj);
            } else {
                userJobRepository.save(scored);
            }
            rescored++;
        }

        log.info("Rescored {} jobs for user {}", rescored, userId);
        return rescored;
    }

    public Page<MatchResultDTO> getTopMatches(Long userId, Pageable pageable) {
        return userJobRepository.findByUserIdOrderByMatchScoreDesc(userId, pageable)
                .map(this::toMatchResult);
    }

    @SuppressWarnings("unchecked")
    private UserJob scoreJob(User user, Job job) {
        Map<String, Object> prefs = user.getPreferences();
        if (prefs == null) prefs = Map.of();

        String desc = (job.getDescription() != null ? job.getDescription() : "").toLowerCase();
        String jobRole = (job.getRole() != null ? job.getRole() : "").toLowerCase();
        String jobLocation = (job.getLocation() != null ? job.getLocation() : "").toLowerCase();

        List<String> reasons = new ArrayList<>();
        double score = 0;

        // --- Role matching (25 pts) ---
        List<String> preferredRoles = prefs.containsKey("roles")
                ? (List<String>) prefs.get("roles") : List.of();
        for (String role : preferredRoles) {
            if (jobRole.contains(role.toLowerCase()) || desc.contains(role.toLowerCase())) {
                score += 25;
                reasons.add("Role matches: " + role);
                break;
            }
        }

        // --- Location matching (15 pts) ---
        List<String> preferredLocations = prefs.containsKey("locations")
                ? (List<String>) prefs.get("locations") : List.of();
        boolean locationMatched = false;
        for (String loc : preferredLocations) {
            if (jobLocation.contains(loc.toLowerCase()) || "remote".equalsIgnoreCase(job.getRemoteType())) {
                score += 15;
                reasons.add("Location matches: " + loc);
                locationMatched = true;
                break;
            }
        }
        if (!locationMatched && user.getCity() != null && !user.getCity().isBlank()) {
            if (jobLocation.contains(user.getCity().toLowerCase())) {
                score += 15;
                reasons.add("Near your city: " + user.getCity());
            }
        }

        // --- Skills matching (25 pts) ---
        List<String> skills = prefs.containsKey("skills")
                ? (List<String>) prefs.get("skills") : List.of();
        int skillMatches = 0;
        List<String> matchedSkills = new ArrayList<>();
        for (String skill : skills) {
            if (desc.contains(skill.toLowerCase())) {
                skillMatches++;
                matchedSkills.add(skill);
            }
        }
        if (!skills.isEmpty()) {
            double skillScore = ((double) skillMatches / skills.size()) * 25;
            score += skillScore;
            if (skillMatches > 0) {
                reasons.add("Skills: " + String.join(", ", matchedSkills) + " (" + skillMatches + "/" + skills.size() + ")");
            }
        }

        // --- Experience level matching (15 pts) ---
        if (user.getExperienceLevel() != null && job.getExperienceLevel() != null) {
            int userRank = LEVEL_RANK.getOrDefault(user.getExperienceLevel().toLowerCase(), 0);
            int jobRank = LEVEL_RANK.getOrDefault(job.getExperienceLevel().toLowerCase(), 0);
            if (userRank == jobRank) {
                score += 15;
                reasons.add("Experience level: exact match (" + job.getExperienceLevel() + ")");
            } else if (Math.abs(userRank - jobRank) == 1) {
                score += 8;
                reasons.add("Experience level: close match (" + user.getExperienceLevel() + " vs " + job.getExperienceLevel() + ")");
            } else if (userRank < jobRank) {
                reasons.add("Experience level: underqualified (" + user.getExperienceLevel() + " vs " + job.getExperienceLevel() + ")");
            }
        }

        // --- Salary range overlap (10 pts) ---
        if (user.getDesiredSalaryMin() != null && job.getSalaryMax() != null) {
            if (job.getSalaryMax() >= user.getDesiredSalaryMin()) {
                score += 10;
                reasons.add("Salary in range");
            } else {
                reasons.add("Salary below desired minimum");
            }
        } else if (job.getSalaryMin() != null && job.getSalaryMin() >= 100000) {
            score += 5;
            reasons.add("Competitive salary");
        }

        // --- Job recency (10 pts) ---
        if (job.getPostedDate() != null) {
            long daysAgo = ChronoUnit.DAYS.between(job.getPostedDate(), LocalDate.now());
            if (daysAgo <= 3) {
                score += 10;
                reasons.add("Posted recently (< 3 days)");
            } else if (daysAgo <= 7) {
                score += 6;
                reasons.add("Posted this week");
            } else if (daysAgo <= 14) {
                score += 3;
                reasons.add("Posted within 2 weeks");
            }
        }

        score = Math.min(score, 100);

        UserJob userJob = new UserJob();
        userJob.setUserId(user.getId());
        userJob.setJobId(job.getId());
        userJob.setMatchScore(BigDecimal.valueOf(Math.round(score * 100.0) / 100.0));
        userJob.setMatchReasons(reasons);
        userJob.setStatus("new");
        userJob.setCreatedAt(LocalDateTime.now());
        userJob.setUpdatedAt(LocalDateTime.now());
        return userJob;
    }

    private MatchResultDTO toMatchResult(UserJob userJob) {
        MatchResultDTO dto = new MatchResultDTO();
        dto.setJobId(userJob.getJobId());
        dto.setMatchScore(userJob.getMatchScore());
        dto.setMatchReasons(userJob.getMatchReasons());
        dto.setStatus(userJob.getStatus());
        if (userJob.getJob() != null) {
            dto.setJob(JobDTO.from(userJob.getJob()));
        }
        return dto;
    }
}
