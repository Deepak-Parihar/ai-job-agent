package com.jobagent.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardStatsDTO {
    private long totalJobs;
    private long topMatches;
    private long resumesGenerated;
    private long totalApplications;
    private long appliedCount;
    private long interviewCount;
    private long offerCount;
}
