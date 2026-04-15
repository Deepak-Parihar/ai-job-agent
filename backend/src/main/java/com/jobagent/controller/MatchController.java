package com.jobagent.controller;

import com.jobagent.dto.MatchResultDTO;
import com.jobagent.service.JobMatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/match")
@RequiredArgsConstructor
public class MatchController {

    private final JobMatchService matchService;

    @Value("${app.default-user-id}")
    private Long defaultUserId;

    @PostMapping("/batch")
    public ResponseEntity<Map<String, Object>> scoreBatch() {
        int scored = matchService.scoreBatch(defaultUserId);
        return ResponseEntity.ok(Map.of(
                "message", "Batch scoring completed",
                "jobsScored", scored
        ));
    }

    @PostMapping("/rescore")
    public ResponseEntity<Map<String, Object>> rescoreAll() {
        int rescored = matchService.rescoreAll(defaultUserId);
        return ResponseEntity.ok(Map.of(
                "message", "Rescore completed",
                "jobsRescored", rescored
        ));
    }

    @GetMapping("/top")
    public Page<MatchResultDTO> getTopMatches(
            @RequestParam(defaultValue = "20") int limit) {
        return matchService.getTopMatches(defaultUserId, PageRequest.of(0, limit));
    }
}
