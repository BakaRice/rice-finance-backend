package com.ricefinance.backend.domain;

import com.ricefinance.backend.user.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AssetAccountRepository extends JpaRepository<AssetAccount, UUID> {
    Optional<AssetAccount> findByUserAndClientUid(User user, String clientUid);

    @Query("select a from AssetAccount a where a.user = :user and a.updatedAt > :since")
    List<AssetAccount> findChangedSince(User user, Instant since);
}
