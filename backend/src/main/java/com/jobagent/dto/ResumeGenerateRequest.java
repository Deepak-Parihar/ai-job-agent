package com.jobagent.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ResumeGenerateRequest {
    @NotNull
    private Long jobId;
}
