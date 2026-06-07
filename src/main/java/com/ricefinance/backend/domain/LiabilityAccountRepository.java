package com.ricefinance.backend.domain;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LiabilityAccountRepository extends JpaRepository<LiabilityAccount, UUID> {
    Optional<LiabilityAccount> findByUserIdAndClientUid(UUID userId, String clientUid);

    @Query("select l from LiabilityAccount l where l.userId = :userId and l.updatedAt > :since")
    List<LiabilityAccount> findChangedSince(@Param("userId") UUID userId, @Param("since") Instant since);
}
