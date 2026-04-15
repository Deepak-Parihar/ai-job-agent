package com.jobagent.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateApplicationRequest {
    @NotNull
    private Long jobId;
    private Long resumeVersionId;
    private String method;
    private String notes;
}
