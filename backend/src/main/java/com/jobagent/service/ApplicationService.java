package com.jobagent.service;

import com.jobagent.dto.ApplicationDTO;
import com.jobagent.dto.CreateApplicationRequest;
import com.jobagent.dto.DashboardStatsDTO;
import com.jobagent.dto.UpdateApplicationRequest;
import com.jobagent.model.Application;
import com.jobagent.repository.ApplicationRepository;
import com.jobagent.repository.JobRepository;
import com.jobagent.repository.ResumeVersionRepository;
import com.jobagent.repository.UserJobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private static final Set<String> VALID_STATUSES = Set.of(
            "draft", "submitted", "interview", "rejected", "offer", "withdrawn"
    );

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserJobRepository userJobRepository;
    private final ResumeVersionRepository resumeVersionRepository;

    @Transactional(readOnly = true)
    public List<ApplicationDTO> findByUser(Long userId) {
        return applicationRepository.findByUserIdWithJob(userId)
                .stream()
                .map(ApplicationDTO::from)
                .toList();
    }

    @Transactional
    public ApplicationDTO create(Long userId, CreateApplicationRequest request) {
        jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new IllegalArgumentException("Job not found: " + request.getJobId()));

        applicationRepository.findByUserIdAndJobId(userId, request.getJobId())
                .ifPresent(existing -> {
                    throw new IllegalStateException("Application already exists for this job (id: " + existing.getId() + ")");
                });

        Application app = new Application();
        app.setUserId(userId);
        app.setJobId(request.getJobId());
        app.setResumeVersionId(request.getResumeVersionId());
        app.setStatus("submitted");
        app.setAppliedDate(LocalDate.now());
        app.setMethod(request.getMethod() != null ? request.getMethod() : "manual");
        app.setNotes(request.getNotes());
        app.setCreatedAt(LocalDateTime.now());
        app.setUpdatedAt(LocalDateTime.now());

        Application saved = applicationRepository.save(app);

        userJobRepository.findByUserIdAndJobId(userId, request.getJobId())
                .ifPresent(uj -> {
                    uj.setStatus("applied");
                    uj.setUpdatedAt(LocalDateTime.now());
                    userJobRepository.save(uj);
                });

        return ApplicationDTO.from(saved);
    }

    @Transactional
    public ApplicationDTO update(Long id, UpdateApplicationRequest request) {
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found: " + id));

        if (request.getStatus() != null) {
            if (!VALID_STATUSES.contains(request.getStatus())) {
                throw new IllegalArgumentException("Invalid status: " + request.getStatus()
                        + ". Valid values: " + VALID_STATUSES);
            }
            app.setStatus(request.getStatus());
        }
        if (request.getResponseDate() != null) app.setResponseDate(request.getResponseDate());
        if (request.getNotes() != null) app.setNotes(request.getNotes());
        app.setUpdatedAt(LocalDateTime.now());

        return ApplicationDTO.from(applicationRepository.save(app));
    }

    public DashboardStatsDTO getDashboardStats(Long userId) {
        return DashboardStatsDTO.builder()
                .totalJobs(jobRepository.count())
                .topMatches(userJobRepository.countByUserId(userId))
                .resumesGenerated(resumeVersionRepository.countByUserId(userId))
                .totalApplications(applicationRepository.countByUserId(userId))
                .appliedCount(applicationRepository.countByUserIdAndStatus(userId, "submitted"))
                .interviewCount(applicationRepository.countByUserIdAndStatus(userId, "interview"))
                .offerCount(applicationRepository.countByUserIdAndStatus(userId, "offer"))
                .build();
    }
}
