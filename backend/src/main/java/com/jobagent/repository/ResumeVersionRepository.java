package com.jobagent.repository;

import com.jobagent.model.ResumeVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResumeVersionRepository extends JpaRepository<ResumeVersion, Long> {

    List<ResumeVersion> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<ResumeVersion> findByUserIdAndJobId(Long userId, Long jobId);

    long countByUserId(Long userId);
}
