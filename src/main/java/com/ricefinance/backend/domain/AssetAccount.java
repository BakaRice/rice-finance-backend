package com.ricefinance.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "asset_accounts")
public class AssetAccount {
    @Id
    private UUID id;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Column(name = "client_uid", nullable = false)
    private String clientUid;
    private String name;
    private String type;
    private String platform;
    private String currency;
    private BigDecimal amount;
    @Column(name = "share_count")
    private BigDecimal shareCount;
    private String risk;
    private String liquidity;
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

    protected AssetAccount() {
    }

    public AssetAccount(UUID userId, String clientUid) {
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
    public String getName() { return name; }
    public String getType() { return type; }
    public String getPlatform() { return platform; }
    public String getCurrency() { return currency; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getShareCount() { return shareCount; }
    public String getRisk() { return risk; }
    public String getLiquidity() { return liquidity; }
    public String getNote() { return note; }
    public Instant getClientUpdatedAt() { return clientUpdatedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getDeletedAt() { return deletedAt; }
    public int getVersion() { return version; }

    public void apply(String name, String type, String platform, String currency, BigDecimal amount,
                      BigDecimal shareCount, String risk, String liquidity, String note,
                      Instant clientUpdatedAt, Instant deletedAt) {
        this.name = name;
        this.type = type;
        this.platform = platform == null ? "" : platform;
        this.currency = currency;
        this.amount = amount;
        this.shareCount = shareCount;
        this.risk = risk;
        this.liquidity = liquidity;
        this.note = note == null ? "" : note;
        this.clientUpdatedAt = clientUpdatedAt;
        this.deletedAt = deletedAt;
        this.updatedAt = Instant.now();
        this.version += 1;
    }
}
