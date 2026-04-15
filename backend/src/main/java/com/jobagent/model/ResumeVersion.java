package com.jobagent.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "resume_versions")
@Data
@NoArgsConstructor
public class ResumeVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    private Long jobId;

    private String label;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String latexContent;

    @Column(length = 500)
    private String pdfPath;

    @Column(precision = 5, scale = 2)
    private BigDecimal atsScore;

    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "jobId", insertable = false, updatable = false)
    private Job job;
}
