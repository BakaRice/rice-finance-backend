package com.ricefinance.backend.domain;

import com.ricefinance.backend.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "reports")
public class Report {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;
    @Column(name = "client_uid", nullable = false)
    private String clientUid;
    private String title;
    @Column(name = "report_type")
    private String reportType;
    private String markdown;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "summary_json", columnDefinition = "jsonb")
    private String summaryJson;
    @Column(name = "generated_at")
    private Instant generatedAt;
    @Column(name = "client_updated_at")
    private Instant clientUpdatedAt;
    @Column(name = "created_at")
    private Instant createdAt;
    @Column(name = "updated_at")
    private Instant updatedAt;
    @Column(name = "deleted_at")
    private Instant deletedAt;
    private int version;

    protected Report() {
    }

    public Report(User user, String clientUid) {
        Instant now = Instant.now();
        this.id = UUID.randomUUID();
        this.user = user;
        this.clientUid = clientUid;
        this.createdAt = now;
        this.updatedAt = now;
        this.version = 0;
    }

    public String getClientUid() { return clientUid; }
    public String getTitle() { return title; }
    public String getReportType() { return reportType; }
    public String getMarkdown() { return markdown; }
    public String getSummaryJson() { return summaryJson; }
    public Instant getGeneratedAt() { return generatedAt; }
    public Instant getClientUpdatedAt() { return clientUpdatedAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getDeletedAt() { return deletedAt; }
    public int getVersion() { return version; }

    public void apply(String title, String reportType, String markdown, String summaryJson,
                      Instant generatedAt, Instant clientUpdatedAt, Instant deletedAt) {
        this.title = title;
        this.reportType = reportType;
        this.markdown = markdown;
        this.summaryJson = summaryJson;
        this.generatedAt = generatedAt;
        this.clientUpdatedAt = clientUpdatedAt;
        this.deletedAt = deletedAt;
        this.updatedAt = Instant.now();
        this.version += 1;
    }
}
