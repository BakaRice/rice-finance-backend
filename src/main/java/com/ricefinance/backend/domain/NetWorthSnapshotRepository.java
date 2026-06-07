package com.ricefinance.backend.domain;

import com.ricefinance.backend.user.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface NetWorthSnapshotRepository extends JpaRepository<NetWorthSnapshot, UUID> {
    Optional<NetWorthSnapshot> findByUserAndClientUid(User user, String clientUid);

    @Query("select s from NetWorthSnapshot s where s.user = :user and s.updatedAt > :since")
    List<NetWorthSnapshot> findChangedSince(User user, Instant since);
}
