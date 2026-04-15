package com.jobagent.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class UpdateUserProfileRequest {
    private String name;
    private Integer experienceYears;
    private String experienceLevel;
    private String city;
    private Integer desiredSalaryMin;
    private Integer desiredSalaryMax;
    private List<String> jobTypes;
    private String summary;
    private String linkedinUrl;
    private String githubUrl;
    private Map<String, Object> preferences;
}
