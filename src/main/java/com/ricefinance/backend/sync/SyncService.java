package com.ricefinance.backend.sync;

import com.ricefinance.backend.common.ApiException;
import com.ricefinance.backend.domain.AssetAccount;
import com.ricefinance.backend.domain.AssetAccountRepository;
import com.ricefinance.backend.domain.LiabilityAccount;
import com.ricefinance.backend.domain.LiabilityAccountRepository;
import com.ricefinance.backend.domain.NetWorthSnapshot;
import com.ricefinance.backend.domain.NetWorthSnapshotRepository;
import com.ricefinance.backend.domain.Report;
import com.ricefinance.backend.domain.ReportRepository;
import com.ricefinance.backend.domain.SnapshotItem;
import com.ricefinance.backend.domain.SnapshotItemRepository;
import com.ricefinance.backend.sync.SyncDtos.AcceptedDto;
import com.ricefinance.backend.sync.SyncDtos.AssetDto;
import com.ricefinance.backend.sync.SyncDtos.ChangesResponse;
import com.ricefinance.backend.sync.SyncDtos.ConflictDto;
import com.ricefinance.backend.sync.SyncDtos.DeletionDto;
import com.ricefinance.backend.sync.SyncDtos.LiabilityDto;
import com.ricefinance.backend.sync.SyncDtos.PushRequest;
import com.ricefinance.backend.sync.SyncDtos.PushResponse;
import com.ricefinance.backend.sync.SyncDtos.ReportDto;
import com.ricefinance.backend.sync.SyncDtos.SnapshotDto;
import com.ricefinance.backend.sync.SyncDtos.SnapshotItemDto;
import com.ricefinance.backend.user.User;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SyncService {
    private final AssetAccountRepository assetRepository;
    private final LiabilityAccountRepository liabilityRepository;
    private final NetWorthSnapshotRepository snapshotRepository;
    private final SnapshotItemRepository snapshotItemRepository;
    private final ReportRepository reportRepository;

    public SyncService(
            AssetAccountRepository assetRepository,
            LiabilityAccountRepository liabilityRepository,
            NetWorthSnapshotRepository snapshotRepository,
            SnapshotItemRepository snapshotItemRepository,
            ReportRepository reportRepository
    ) {
        this.assetRepository = assetRepository;
        this.liabilityRepository = liabilityRepository;
        this.snapshotRepository = snapshotRepository;
        this.snapshotItemRepository = snapshotItemRepository;
        this.reportRepository = reportRepository;
    }

    @Transactional(readOnly = true)
    public ChangesResponse changes(User user, Instant since) {
        UUID userId = user.getId();
        Instant serverTime = Instant.now();
        List<AssetAccount> changedAssets = assetRepository.findChangedSince(userId, since);
        List<LiabilityAccount> changedLiabilities = liabilityRepository.findChangedSince(userId, since);
        List<NetWorthSnapshot> changedSnapshots = snapshotRepository.findChangedSince(userId, since);
        List<Report> changedReports = reportRepository.findChangedSince(userId, since);

        List<DeletionDto> deletions = new ArrayList<>();
        changedAssets.stream()
                .filter(asset -> asset.getDeletedAt() != null)
                .forEach(asset -> deletions.add(new DeletionDto("asset", asset.getClientUid(), asset.getDeletedAt())));
        changedLiabilities.stream()
                .filter(liability -> liability.getDeletedAt() != null)
                .forEach(liability -> deletions.add(new DeletionDto("liability", liability.getClientUid(), liability.getDeletedAt())));
        changedSnapshots.stream()
                .filter(snapshot -> snapshot.getDeletedAt() != null)
                .forEach(snapshot -> deletions.add(new DeletionDto("snapshot", snapshot.getClientUid(), snapshot.getDeletedAt())));
        changedReports.stream()
                .filter(report -> report.getDeletedAt() != null)
                .forEach(report -> deletions.add(new DeletionDto("report", report.getClientUid(), report.getDeletedAt())));

        return new ChangesResponse(
                serverTime,
                changedAssets.stream().filter(asset -> asset.getDeletedAt() == null).map(AssetDto::from).toList(),
                changedLiabilities.stream().filter(liability -> liability.getDeletedAt() == null).map(LiabilityDto::from).toList(),
                changedSnapshots.stream().filter(snapshot -> snapshot.getDeletedAt() == null).map(SnapshotDto::from).toList(),
                snapshotItemRepository.findChangedSince(userId, since).stream().map(SnapshotItemDto::from).toList(),
                changedReports.stream().filter(report -> report.getDeletedAt() == null).map(ReportDto::from).toList(),
                deletions);
    }

    @Transactional
    public PushResponse push(User user, PushRequest request) {
        List<AcceptedDto> accepted = new ArrayList<>();
        List<ConflictDto> conflicts = new ArrayList<>();

        request.changes().assetsOrEmpty().forEach(dto -> upsertAsset(user, dto, accepted, conflicts));
        request.changes().liabilitiesOrEmpty().forEach(dto -> upsertLiability(user, dto, accepted, conflicts));
        request.changes().snapshotsOrEmpty().forEach(dto -> upsertSnapshot(user, dto, accepted, conflicts));
        request.changes().snapshotItemsOrEmpty().forEach(dto -> upsertSnapshotItem(user, dto, accepted));
        request.changes().reportsOrEmpty().forEach(dto -> upsertReport(user, dto, accepted, conflicts));

        return new PushResponse(Instant.now(), accepted, conflicts);
    }

    private void upsertAsset(User user, AssetDto dto, List<AcceptedDto> accepted, List<ConflictDto> conflicts) {
        UUID userId = user.getId();
        AssetAccount asset = assetRepository.findByUserIdAndClientUid(userId, dto.clientUid())
                .orElseGet(() -> new AssetAccount(userId, dto.clientUid()));
        if (isConflict(dto.version(), dto.clientUpdatedAt(), asset.getVersion(), asset.getClientUpdatedAt())) {
            conflicts.add(new ConflictDto("asset", dto.clientUid(), asset.getVersion(), asset.getUpdatedAt()));
            return;
        }
        asset.apply(dto.name(), dto.type(), dto.platform(), dto.currency(), dto.amount(), dto.shareCount(),
                dto.risk(), dto.liquidity(), dto.note(), dto.clientUpdatedAt(), dto.deletedAt());
        assetRepository.save(asset);
        accepted.add(new AcceptedDto("asset", dto.clientUid(), asset.getVersion()));
    }

    private void upsertLiability(User user, LiabilityDto dto, List<AcceptedDto> accepted, List<ConflictDto> conflicts) {
        UUID userId = user.getId();
        LiabilityAccount liability = liabilityRepository.findByUserIdAndClientUid(userId, dto.clientUid())
                .orElseGet(() -> new LiabilityAccount(userId, dto.clientUid()));
        if (isConflict(dto.version(), dto.clientUpdatedAt(), liability.getVersion(), liability.getClientUpdatedAt())) {
            conflicts.add(new ConflictDto("liability", dto.clientUid(), liability.getVersion(), liability.getUpdatedAt()));
            return;
        }
        liability.apply(dto.name(), dto.type(), dto.currency(), dto.amount(), dto.dueDate(),
                dto.note(), dto.clientUpdatedAt(), dto.deletedAt());
        liabilityRepository.save(liability);
        accepted.add(new AcceptedDto("liability", dto.clientUid(), liability.getVersion()));
    }

    private void upsertSnapshot(User user, SnapshotDto dto, List<AcceptedDto> accepted, List<ConflictDto> conflicts) {
        UUID userId = user.getId();
        NetWorthSnapshot snapshot = snapshotRepository.findByUserIdAndClientUid(userId, dto.clientUid())
                .orElseGet(() -> new NetWorthSnapshot(userId, dto.clientUid()));
        if (isConflict(dto.version(), dto.clientUpdatedAt(), snapshot.getVersion(), snapshot.getClientUpdatedAt())) {
            conflicts.add(new ConflictDto("snapshot", dto.clientUid(), snapshot.getVersion(), snapshot.getUpdatedAt()));
            return;
        }
        snapshot.apply(dto.snapshotDate(), dto.totalAssets(), dto.totalLiabilities(), dto.netWorth(),
                dto.currency(), dto.note(), dto.clientUpdatedAt(), dto.deletedAt());
        snapshotRepository.save(snapshot);
        accepted.add(new AcceptedDto("snapshot", dto.clientUid(), snapshot.getVersion()));
    }

    private void upsertSnapshotItem(User user, SnapshotItemDto dto, List<AcceptedDto> accepted) {
        UUID userId = user.getId();
        snapshotRepository.findByUserIdAndClientUid(userId, dto.snapshotClientUid())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Snapshot does not exist: " + dto.snapshotClientUid()));
        SnapshotItem item = snapshotItemRepository.findByUserIdAndClientUid(userId, dto.clientUid())
                .orElseGet(() -> new SnapshotItem(userId, dto.snapshotClientUid(), dto.clientUid()));
        item.apply(dto.snapshotClientUid(), dto.sourceName(), dto.amount(), dto.category(), dto.risk(), dto.liquidity(), dto.liability());
        snapshotItemRepository.save(item);
        accepted.add(new AcceptedDto("snapshotItem", dto.clientUid(), 1));
    }

    private void upsertReport(User user, ReportDto dto, List<AcceptedDto> accepted, List<ConflictDto> conflicts) {
        UUID userId = user.getId();
        Report report = reportRepository.findByUserIdAndClientUid(userId, dto.clientUid())
                .orElseGet(() -> new Report(userId, dto.clientUid()));
        if (isConflict(dto.version(), dto.clientUpdatedAt(), report.getVersion(), report.getClientUpdatedAt())) {
            conflicts.add(new ConflictDto("report", dto.clientUid(), report.getVersion(), report.getUpdatedAt()));
            return;
        }
        report.apply(dto.title(), dto.reportType(), dto.markdown(), dto.summaryJson(),
                dto.generatedAt(), dto.clientUpdatedAt(), dto.deletedAt());
        reportRepository.save(report);
        accepted.add(new AcceptedDto("report", dto.clientUid(), report.getVersion()));
    }

    private boolean isConflict(int clientVersion, Instant clientUpdatedAt, int serverVersion, Instant serverClientUpdatedAt) {
        if (serverVersion == 0 || clientVersion >= serverVersion || serverClientUpdatedAt == null) {
            return false;
        }
        return clientUpdatedAt.isBefore(serverClientUpdatedAt);
    }
}
