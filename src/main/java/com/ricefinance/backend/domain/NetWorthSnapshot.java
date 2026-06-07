package com.ricefinance.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "net_worth_snapshots")
public class NetWorthSnapshot {
    @Id
    private UUID id;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Column(name = "client_uid", nullable = false)
    private String clientUid;
    @Column(name = "snapshot_date")
    private Instant snapshotDate;
    @Column(name = "total_assets")
    private BigDecimal totalAssets;
    @Column(name = "total_liabilities")
    private BigDecimal totalLiabilities;
    @Column(name = "net_worth")
    private BigDecimal netWorth;
    private String currency;
    private String note;
    @Column(name = "client_updated_at")
    private Instant clientUpdatedAt;
    @Column(name = "created_at")
    private Instant createdAt;
    @Column(name = "updated_at")
    private Instant updatedAt;
    @Column(name = "deleted_at")
    private Instant deletedAt;
    private int version;

    protected NetWorthSnapshot() {
    }

    public NetWorthSnapshot(UUID userId, String clientUid) {
        Instant now = Instant.now();
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.clientUid = clientUid;
        this.createdAt = now;
        this.updatedAt = now;
        this.version = 0;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getClientUid() { return clientUid; }
    public Instant getSnapshotDate() { return snapshotDate; }
    public BigDecimal getTotalAssets() { return totalAssets; }
    public BigDecimal getTotalLiabilities() { return totalLiabilities; }
    public BigDecimal getNetWorth() { return netWorth; }
    public String getCurrency() { return currency; }
    public String getNote() { return note; }
    public Instant getClientUpdatedAt() { return clientUpdatedAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getDeletedAt() { return deletedAt; }
    public int getVersion() { return version; }

    public void apply(Instant snapshotDate, BigDecimal totalAssets, BigDecimal totalLiabilities,
                      BigDecimal netWorth, String currency, String note,
                      Instant clientUpdatedAt, Instant deletedAt) {
        this.snapshotDate = snapshotDate;
        this.totalAssets = totalAssets;
        this.totalLiabilities = totalLiabilities;
        this.netWorth = netWorth;
        this.currency = currency;
        this.note = note == null ? "" : note;
        this.clientUpdatedAt = clientUpdatedAt;
        this.deletedAt = deletedAt;
        this.updatedAt = Instant.now();
        this.version += 1;
    }
}
