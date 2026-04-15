package com.jobagent.dto;

import com.jobagent.model.User;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class UserProfileDTO {
    private Long id;
    private String name;
    private String email;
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

    public static UserProfileDTO from(User user) {
        UserProfileDTO dto = new UserProfileDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setExperienceYears(user.getExperienceYears());
        dto.setExperienceLevel(user.getExperienceLevel());
        dto.setCity(user.getCity());
        dto.setDesiredSalaryMin(user.getDesiredSalaryMin());
        dto.setDesiredSalaryMax(user.getDesiredSalaryMax());
        dto.setJobTypes(user.getJobTypes());
        dto.setSummary(user.getSummary());
        dto.setLinkedinUrl(user.getLinkedinUrl());
        dto.setGithubUrl(user.getGithubUrl());
        dto.setPreferences(user.getPreferences());
        return dto;
    }
}
