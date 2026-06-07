package com.ricefinance.backend.domain;

import com.ricefinance.backend.user.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ReportRepository extends JpaRepository<Report, UUID> {
    Optional<Report> findByUserAndClientUid(User user, String clientUid);

    @Query("select r from Report r where r.user = :user and r.updatedAt > :since")
    List<Report> findChangedSince(User user, Instant since);
}
