package com.jobagent.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "jobs", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"externalId", "source"})
})
@Data
@NoArgsConstructor
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String externalId;
    private String source;

    @Column(nullable = false)
    private String company;

    @Column(nullable = false)
    private String role;

    private String location;
    private String remoteType;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 2048)
    private String url;

    private Integer salaryMin;
    private Integer salaryMax;

    @Column(length = 20)
    private String experienceLevel;

    @Column(length = 30)
    private String jobType;

    private LocalDate postedDate;
    private LocalDateTime scrapedAt;
    private LocalDateTime createdAt;
}
