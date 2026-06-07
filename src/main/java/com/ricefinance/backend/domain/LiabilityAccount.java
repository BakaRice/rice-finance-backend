package com.ricefinance.backend.domain;

import com.ricefinance.backend.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "liability_accounts")
public class LiabilityAccount {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;
    @Column(name = "client_uid", nullable = false)
    private String clientUid;
    private String name;
    private String type;
    private String currency;
    private BigDecimal amount;
    @Column(name = "due_date")
    private LocalDate dueDate;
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

    protected LiabilityAccount() {
    }

    public LiabilityAccount(User user, String clientUid) {
        Instant now = Instant.now();
        this.id = UUID.randomUUID();
        this.user = user;
        this.clientUid = clientUid;
        this.createdAt = now;
        this.updatedAt = now;
        this.version = 0;
    }

    public UUID getId() { return id; }
    public String getClientUid() { return clientUid; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getCurrency() { return currency; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getDueDate() { return dueDate; }
    public String getNote() { return note; }
    public Instant getClientUpdatedAt() { return clientUpdatedAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getDeletedAt() { return deletedAt; }
    public int getVersion() { return version; }

    public void apply(String name, String type, String currency, BigDecimal amount, LocalDate dueDate,
                      String note, Instant clientUpdatedAt, Instant deletedAt) {
        this.name = name;
        this.type = type;
        this.currency = currency;
        this.amount = amount;
        this.dueDate = dueDate;
        this.note = note == null ? "" : note;
        this.clientUpdatedAt = clientUpdatedAt;
        this.deletedAt = deletedAt;
        this.updatedAt = Instant.now();
        this.version += 1;
    }
}
