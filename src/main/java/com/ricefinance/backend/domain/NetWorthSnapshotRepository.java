package com.ricefinance.backend.domain;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NetWorthSnapshotRepository extends JpaRepository<NetWorthSnapshot, UUID> {
    Optional<NetWorthSnapshot> findByUserIdAndClientUid(UUID userId, String clientUid);

    @Query("select s from NetWorthSnapshot s where s.userId = :userId and s.updatedAt > :since")
    List<NetWorthSnapshot> findChangedSince(@Param("userId") UUID userId, @Param("since") Instant since);
}
