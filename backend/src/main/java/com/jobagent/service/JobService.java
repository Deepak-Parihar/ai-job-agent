package com.jobagent.service;

import com.jobagent.dto.JobDTO;
import com.jobagent.model.Job;
import com.jobagent.model.UserJob;
import com.jobagent.repository.JobRepository;
import com.jobagent.repository.UserJobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final UserJobRepository userJobRepository;

    public Page<JobDTO> findFiltered(String company, String role, String location,
                                     String remoteType, String experienceLevel, Integer salaryMin,
                                     Pageable pageable) {
        return jobRepository.findFiltered(company, role, location, remoteType, experienceLevel, salaryMin, pageable)
                .map(JobDTO::from);
    }

    public JobDTO findById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job not found: " + id));
        return JobDTO.from(job);
    }

    public JobDTO findByIdWithMatchScore(Long id, Long userId) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job not found: " + id));
        JobDTO dto = JobDTO.from(job);

        userJobRepository.findByUserIdAndJobId(userId, id)
                .ifPresent(uj -> {
                    dto.setMatchScore(uj.getMatchScore());
                    dto.setMatchReasons(uj.getMatchReasons());
                });

        return dto;
    }

    public Job save(Job job) {
        return jobRepository.save(job);
    }

    public long count() {
        return jobRepository.count();
    }
}
