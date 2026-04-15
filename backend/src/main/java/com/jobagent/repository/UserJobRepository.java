package com.jobagent.repository;

import com.jobagent.model.UserJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserJobRepository extends JpaRepository<UserJob, Long> {

    Optional<UserJob> findByUserIdAndJobId(Long userId, Long jobId);

    @Query("SELECT uj FROM UserJob uj JOIN FETCH uj.job WHERE uj.userId = :userId ORDER BY uj.matchScore DESC")
    Page<UserJob> findByUserIdOrderByMatchScoreDesc(@Param("userId") Long userId, Pageable pageable);

    List<UserJob> findByUserIdAndStatus(Long userId, String status);

    long countByUserId(Long userId);
}
