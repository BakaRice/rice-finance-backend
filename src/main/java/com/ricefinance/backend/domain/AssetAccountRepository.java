package com.ricefinance.backend.domain;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AssetAccountRepository extends JpaRepository<AssetAccount, UUID> {
    Optional<AssetAccount> findByUserIdAndClientUid(UUID userId, String clientUid);

    @Query("select a from AssetAccount a where a.userId = :userId and a.updatedAt > :since")
    List<AssetAccount> findChangedSince(@Param("userId") UUID userId, @Param("since") Instant since);
}
