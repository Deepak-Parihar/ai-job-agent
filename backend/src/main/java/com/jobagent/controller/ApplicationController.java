package com.jobagent.controller;

import com.jobagent.dto.ApplicationDTO;
import com.jobagent.dto.CreateApplicationRequest;
import com.jobagent.dto.UpdateApplicationRequest;
import com.jobagent.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @Value("${app.default-user-id}")
    private Long defaultUserId;

    @GetMapping
    public List<ApplicationDTO> listApplications() {
        return applicationService.findByUser(defaultUserId);
    }

    @PostMapping
    public ResponseEntity<ApplicationDTO> createApplication(
            @Valid @RequestBody CreateApplicationRequest request) {
        return ResponseEntity.ok(applicationService.create(defaultUserId, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApplicationDTO> updateApplication(
            @PathVariable Long id,
            @Valid @RequestBody UpdateApplicationRequest request) {
        return ResponseEntity.ok(applicationService.update(id, request));
    }
}
