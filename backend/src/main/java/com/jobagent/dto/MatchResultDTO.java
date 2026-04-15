package com.jobagent.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class MatchResultDTO {
    private Long jobId;
    private JobDTO job;
    private BigDecimal matchScore;
    private List<String> matchReasons;
    private String status;
}
