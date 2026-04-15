package com.jobagent.dto;

import com.jobagent.model.Application;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ApplicationDTO {
    private Long id;
    private Long jobId;
    private JobDTO job;
    private Long resumeVersionId;
    private String status;
    private LocalDate appliedDate;
    private LocalDate responseDate;
    private String method;
    private String notes;
    private LocalDateTime createdAt;

    public static ApplicationDTO from(Application app) {
        ApplicationDTO dto = new ApplicationDTO();
        dto.setId(app.getId());
        dto.setJobId(app.getJobId());
        dto.setResumeVersionId(app.getResumeVersionId());
        dto.setStatus(app.getStatus());
        dto.setAppliedDate(app.getAppliedDate());
        dto.setResponseDate(app.getResponseDate());
        dto.setMethod(app.getMethod());
        dto.setNotes(app.getNotes());
        dto.setCreatedAt(app.getCreatedAt());
        if (app.getJob() != null) {
            dto.setJob(JobDTO.from(app.getJob()));
        }
        return dto;
    }
}
