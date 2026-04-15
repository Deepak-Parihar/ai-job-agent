package com.jobagent.controller;

import com.jobagent.dto.DashboardStatsDTO;
import com.jobagent.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final ApplicationService applicationService;

    @Value("${app.default-user-id}")
    private Long defaultUserId;

    @GetMapping("/stats")
    public DashboardStatsDTO getStats() {
        return applicationService.getDashboardStats(defaultUserId);
    }
}
