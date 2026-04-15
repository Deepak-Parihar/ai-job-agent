package com.jobagent.controller;

import com.jobagent.dto.ResumeGenerateRequest;
import com.jobagent.model.ResumeVersion;
import com.jobagent.repository.ResumeVersionRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeVersionRepository resumeVersionRepository;

    @Value("${app.default-user-id}")
    private Long defaultUserId;

    @GetMapping
    public List<ResumeVersion> listResumes() {
        return resumeVersionRepository.findByUserIdOrderByCreatedAtDesc(defaultUserId);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<Resource> downloadPdf(@PathVariable Long id) {
        ResumeVersion resume = resumeVersionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resume not found: " + id));

        if (resume.getPdfPath() == null) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(Path.of(resume.getPdfPath()));
        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"resume_" + id + ".pdf\"")
                .body(resource);
    }

    @PostMapping("/generate")
    public ResponseEntity<String> generateResume(@Valid @RequestBody ResumeGenerateRequest request) {
        // Phase 2: Will integrate with ResumeService + Ollama + LaTeX compilation
        return ResponseEntity.ok("Resume generation will be available in Phase 2 (AI integration)");
    }
}
