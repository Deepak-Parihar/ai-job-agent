package com.jobagent.dto;

import com.jobagent.model.Job;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class JobDTO {
    private Long id;
    private String company;
    private String role;
    private String location;
    private String remoteType;
    private String description;
    private String url;
    private Integer salaryMin;
    private Integer salaryMax;
    private String experienceLevel;
    private String jobType;
    private LocalDate postedDate;
    private String source;
    private LocalDateTime createdAt;
    private java.math.BigDecimal matchScore;
    private java.util.List<String> matchReasons;

    public static JobDTO from(Job job) {
        JobDTO dto = new JobDTO();
        dto.setId(job.getId());
        dto.setCompany(job.getCompany());
        dto.setRole(job.getRole());
        dto.setLocation(job.getLocation());
        dto.setRemoteType(job.getRemoteType());
        dto.setDescription(job.getDescription());
        dto.setUrl(job.getUrl());
        dto.setSalaryMin(job.getSalaryMin());
        dto.setSalaryMax(job.getSalaryMax());
        dto.setExperienceLevel(job.getExperienceLevel());
        dto.setJobType(job.getJobType());
        dto.setPostedDate(job.getPostedDate());
        dto.setSource(job.getSource());
        dto.setCreatedAt(job.getCreatedAt());
        return dto;
    }
}
