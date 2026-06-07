package com.ricefinance.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "snapshot_items")
public class SnapshotItem {
    @Id
    private UUID id;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Column(name = "snapshot_client_uid", nullable = false)
    private String snapshotClientUid;
    @Column(name = "client_uid", nullable = false)
    private String clientUid;
    @Column(name = "source_name")
    private String sourceName;
    private BigDecimal amount;
    private String category;
    private String risk;
    private String liquidity;
    @Column(name = "is_liability")
    private boolean liability;
    @Column(name = "created_at")
    private Instant createdAt;
    @Column(name = "updated_at")
    private Instant updatedAt;

    protected SnapshotItem() {
    }

    public SnapshotItem(UUID userId, String snapshotClientUid, String clientUid) {
        Instant now = Instant.now();
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.snapshotClientUid = snapshotClientUid;
        this.clientUid = clientUid;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getUserId() { return userId; }
    public String getClientUid() { return clientUid; }
    public String getSnapshotClientUid() { return snapshotClientUid; }
    public String getSourceName() { return sourceName; }
    public BigDecimal getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getRisk() { return risk; }
    public String getLiquidity() { return liquidity; }
    public boolean isLiability() { return liability; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void apply(String snapshotClientUid, String sourceName, BigDecimal amount, String category,
                      String risk, String liquidity, boolean liability) {
        this.snapshotClientUid = snapshotClientUid;
        this.sourceName = sourceName;
        this.amount = amount;
        this.category = category;
        this.risk = risk;
        this.liquidity = liquidity;
        this.liability = liability;
        this.updatedAt = Instant.now();
    }
}
