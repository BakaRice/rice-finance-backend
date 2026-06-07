package com.ricefinance.backend.domain;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReportRepository extends JpaRepository<Report, UUID> {
    Optional<Report> findByUserIdAndClientUid(UUID userId, String clientUid);

    @Query("select r from Report r where r.userId = :userId and r.updatedAt > :since")
    List<Report> findChangedSince(@Param("userId") UUID userId, @Param("since") Instant since);
}
