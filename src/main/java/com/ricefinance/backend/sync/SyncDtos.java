package com.ricefinance.backend.sync;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ricefinance.backend.domain.AssetAccount;
import com.ricefinance.backend.domain.LiabilityAccount;
import com.ricefinance.backend.domain.NetWorthSnapshot;
import com.ricefinance.backend.domain.Report;
import com.ricefinance.backend.domain.SnapshotItem;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class SyncDtos {
    private SyncDtos() {
    }

    public record AssetDto(
            @NotBlank String clientUid,
            @NotBlank String name,
            @NotBlank String type,
            String platform,
            @NotBlank String currency,
            @JsonFormat(shape = JsonFormat.Shape.STRING) @NotNull BigDecimal amount,
            @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal shareCount,
            @NotBlank String risk,
            @NotBlank String liquidity,
            String note,
            @NotNull Instant clientUpdatedAt,
            Instant deletedAt,
            int version
    ) {
        static AssetDto from(AssetAccount asset) {
            return new AssetDto(asset.getClientUid(), asset.getName(), asset.getType(), asset.getPlatform(),
                    asset.getCurrency(), asset.getAmount(), asset.getShareCount(), asset.getRisk(),
                    asset.getLiquidity(), asset.getNote(), asset.getClientUpdatedAt(), asset.getDeletedAt(),
                    asset.getVersion());
        }
    }

    public record LiabilityDto(
            @NotBlank String clientUid,
            @NotBlank String name,
            @NotBlank String type,
            @NotBlank String currency,
            @JsonFormat(shape = JsonFormat.Shape.STRING) @NotNull BigDecimal amount,
            LocalDate dueDate,
            String note,
            @NotNull Instant clientUpdatedAt,
            Instant deletedAt,
            int version
    ) {
        static LiabilityDto from(LiabilityAccount liability) {
            return new LiabilityDto(liability.getClientUid(), liability.getName(), liability.getType(),
                    liability.getCurrency(), liability.getAmount(), liability.getDueDate(), liability.getNote(),
                    liability.getClientUpdatedAt(), liability.getDeletedAt(), liability.getVersion());
        }
    }

    public record SnapshotDto(
            @NotBlank String clientUid,
            @NotNull Instant snapshotDate,
            @JsonFormat(shape = JsonFormat.Shape.STRING) @NotNull BigDecimal totalAssets,
            @JsonFormat(shape = JsonFormat.Shape.STRING) @NotNull BigDecimal totalLiabilities,
            @JsonFormat(shape = JsonFormat.Shape.STRING) @NotNull BigDecimal netWorth,
            @NotBlank String currency,
            String note,
            @NotNull Instant clientUpdatedAt,
            Instant deletedAt,
            int version
    ) {
        static SnapshotDto from(NetWorthSnapshot snapshot) {
            return new SnapshotDto(snapshot.getClientUid(), snapshot.getSnapshotDate(), snapshot.getTotalAssets(),
                    snapshot.getTotalLiabilities(), snapshot.getNetWorth(), snapshot.getCurrency(), snapshot.getNote(),
                    snapshot.getClientUpdatedAt(), snapshot.getDeletedAt(), snapshot.getVersion());
        }
    }

    public record SnapshotItemDto(
            @NotBlank String clientUid,
            @NotBlank String snapshotClientUid,
            @NotBlank String sourceName,
            @JsonFormat(shape = JsonFormat.Shape.STRING) @NotNull BigDecimal amount,
            @NotBlank String category,
            @NotBlank String risk,
            @NotBlank String liquidity,
            boolean liability
    ) {
        static SnapshotItemDto from(SnapshotItem item) {
            return new SnapshotItemDto(item.getClientUid(), item.getSnapshotClientUid(), item.getSourceName(),
                    item.getAmount(), item.getCategory(), item.getRisk(), item.getLiquidity(), item.isLiability());
        }
    }

    public record ReportDto(
            @NotBlank String clientUid,
            @NotBlank String title,
            @NotBlank String reportType,
            @NotNull String markdown,
            String summaryJson,
            @NotNull Instant generatedAt,
            @NotNull Instant clientUpdatedAt,
            Instant deletedAt,
            int version
    ) {
        static ReportDto from(Report report) {
            return new ReportDto(report.getClientUid(), report.getTitle(), report.getReportType(),
                    report.getMarkdown(), report.getSummaryJson(), report.getGeneratedAt(),
                    report.getClientUpdatedAt(), report.getDeletedAt(), report.getVersion());
        }
    }

    public record ChangeSet(
            @Valid List<AssetDto> assets,
            @Valid List<LiabilityDto> liabilities,
            @Valid List<SnapshotDto> snapshots,
            @Valid List<SnapshotItemDto> snapshotItems,
            @Valid List<ReportDto> reports
    ) {
        public List<AssetDto> assetsOrEmpty() { return assets == null ? List.of() : assets; }
        public List<LiabilityDto> liabilitiesOrEmpty() { return liabilities == null ? List.of() : liabilities; }
        public List<SnapshotDto> snapshotsOrEmpty() { return snapshots == null ? List.of() : snapshots; }
        public List<SnapshotItemDto> snapshotItemsOrEmpty() { return snapshotItems == null ? List.of() : snapshotItems; }
        public List<ReportDto> reportsOrEmpty() { return reports == null ? List.of() : reports; }
    }

    public record ChangesResponse(
            Instant serverTime,
            List<AssetDto> assets,
            List<LiabilityDto> liabilities,
            List<SnapshotDto> snapshots,
            List<SnapshotItemDto> snapshotItems,
            List<ReportDto> reports,
            List<DeletionDto> deletions
    ) {
    }

    public record PushRequest(@NotBlank String deviceId, @Valid @NotNull ChangeSet changes) {
    }

    public record PushResponse(Instant serverTime, List<AcceptedDto> accepted, List<ConflictDto> conflicts) {
    }

    public record AcceptedDto(String entity, String clientUid, int version) {
    }

    public record ConflictDto(String entity, String clientUid, int serverVersion, Instant serverUpdatedAt) {
    }

    public record DeletionDto(String entity, String clientUid, Instant deletedAt) {
    }
}
