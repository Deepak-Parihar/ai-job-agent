package com.jobagent.service;

import com.jobagent.dto.UpdateUserProfileRequest;
import com.jobagent.dto.UserProfileDTO;
import com.jobagent.model.User;
import com.jobagent.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserProfileDTO getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        return UserProfileDTO.from(user);
    }

    @Transactional
    public UserProfileDTO updateProfile(Long userId, UpdateUserProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        if (request.getName() != null) user.setName(request.getName());
        if (request.getExperienceYears() != null) user.setExperienceYears(request.getExperienceYears());
        if (request.getExperienceLevel() != null) user.setExperienceLevel(request.getExperienceLevel());
        if (request.getCity() != null) user.setCity(request.getCity());
        if (request.getDesiredSalaryMin() != null) user.setDesiredSalaryMin(request.getDesiredSalaryMin());
        if (request.getDesiredSalaryMax() != null) user.setDesiredSalaryMax(request.getDesiredSalaryMax());
        if (request.getJobTypes() != null) user.setJobTypes(request.getJobTypes());
        if (request.getSummary() != null) user.setSummary(request.getSummary());
        if (request.getLinkedinUrl() != null) user.setLinkedinUrl(request.getLinkedinUrl());
        if (request.getGithubUrl() != null) user.setGithubUrl(request.getGithubUrl());
        if (request.getPreferences() != null) user.setPreferences(request.getPreferences());
        user.setUpdatedAt(LocalDateTime.now());

        return UserProfileDTO.from(userRepository.save(user));
    }
}
