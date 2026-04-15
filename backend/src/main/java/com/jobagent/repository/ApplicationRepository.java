package com.jobagent.repository;

import com.jobagent.model.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    @Query("SELECT a FROM Application a JOIN FETCH a.job WHERE a.userId = :userId ORDER BY a.createdAt DESC")
    List<Application> findByUserIdWithJob(@Param("userId") Long userId);

    List<Application> findByUserIdAndStatus(Long userId, String status);

    Optional<Application> findByUserIdAndJobId(Long userId, Long jobId);

    long countByUserId(Long userId);

    long countByUserIdAndStatus(Long userId, String status);
}
