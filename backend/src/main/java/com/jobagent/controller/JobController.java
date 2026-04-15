package com.jobagent.controller;

import com.jobagent.dto.JobDTO;
import com.jobagent.service.JobScrapingService;
import com.jobagent.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;
    private final JobScrapingService scrapingService;

    @Value("${app.default-user-id}")
    private Long defaultUserId;

    @GetMapping
    public Page<JobDTO> listJobs(
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String remoteType,
            @RequestParam(required = false) String experienceLevel,
            @RequestParam(required = false) Integer salaryMin,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return jobService.findFiltered(company, role, location, remoteType, experienceLevel, salaryMin, pageable);
    }

    @GetMapping("/{id}")
    public JobDTO getJob(@PathVariable Long id) {
        return jobService.findByIdWithMatchScore(id, defaultUserId);
    }

    @PostMapping("/scrape")
    public ResponseEntity<Map<String, Object>> triggerScrape() {
        int added = scrapingService.seedSampleJobs();
        return ResponseEntity.ok(Map.of(
                "message", "Scrape completed",
                "jobsAdded", added
        ));
    }
}
