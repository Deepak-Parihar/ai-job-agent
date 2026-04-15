package com.jobagent.repository;

import com.jobagent.model.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface JobRepository extends JpaRepository<Job, Long> {

    Optional<Job> findByExternalIdAndSource(String externalId, String source);

    @Query("SELECT j FROM Job j WHERE " +
           "(:company IS NULL OR LOWER(CAST(j.company AS String)) LIKE LOWER(CONCAT('%', CAST(:company AS String), '%'))) AND " +
           "(:role IS NULL OR LOWER(CAST(j.role AS String)) LIKE LOWER(CONCAT('%', CAST(:role AS String), '%'))) AND " +
           "(:location IS NULL OR LOWER(CAST(j.location AS String)) LIKE LOWER(CONCAT('%', CAST(:location AS String), '%'))) AND " +
           "(:remoteType IS NULL OR j.remoteType = :remoteType) AND " +
           "(:experienceLevel IS NULL OR j.experienceLevel = :experienceLevel) AND " +
           "(:salaryMin IS NULL OR j.salaryMax >= :salaryMin)")
    Page<Job> findFiltered(
        @Param("company") String company,
        @Param("role") String role,
        @Param("location") String location,
        @Param("remoteType") String remoteType,
        @Param("experienceLevel") String experienceLevel,
        @Param("salaryMin") Integer salaryMin,
        Pageable pageable
    );
}
