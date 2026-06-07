package com.ricefinance.backend.domain;

import com.ricefinance.backend.user.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LiabilityAccountRepository extends JpaRepository<LiabilityAccount, UUID> {
    Optional<LiabilityAccount> findByUserAndClientUid(User user, String clientUid);

    @Query("select l from LiabilityAccount l where l.user = :user and l.updatedAt > :since")
    List<LiabilityAccount> findChangedSince(User user, Instant since);
}
