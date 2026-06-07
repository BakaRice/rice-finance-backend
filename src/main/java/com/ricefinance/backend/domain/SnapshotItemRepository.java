package com.ricefinance.backend.domain;

import com.ricefinance.backend.user.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SnapshotItemRepository extends JpaRepository<SnapshotItem, UUID> {
    Optional<SnapshotItem> findByUserAndClientUid(User user, String clientUid);

    @Query("select i from SnapshotItem i where i.user = :user and i.updatedAt > :since")
    List<SnapshotItem> findChangedSince(User user, Instant since);
}
