package com.jobagent.controller;

import com.jobagent.dto.UpdateUserProfileRequest;
import com.jobagent.dto.UserProfileDTO;
import com.jobagent.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Value("${app.default-user-id}")
    private Long defaultUserId;

    @GetMapping("/profile")
    public UserProfileDTO getProfile() {
        return userService.getProfile(defaultUserId);
    }

    @PutMapping("/profile")
    public ResponseEntity<UserProfileDTO> updateProfile(@RequestBody UpdateUserProfileRequest request) {
        return ResponseEntity.ok(userService.updateProfile(defaultUserId, request));
    }
}
