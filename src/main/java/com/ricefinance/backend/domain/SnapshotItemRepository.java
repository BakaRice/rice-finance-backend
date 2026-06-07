package com.ricefinance.backend.domain;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SnapshotItemRepository extends JpaRepository<SnapshotItem, UUID> {
    Optional<SnapshotItem> findByUserIdAndClientUid(UUID userId, String clientUid);

    @Query("select i from SnapshotItem i where i.userId = :userId and i.updatedAt > :since")
    List<SnapshotItem> findChangedSince(@Param("userId") UUID userId, @Param("since") Instant since);
}
