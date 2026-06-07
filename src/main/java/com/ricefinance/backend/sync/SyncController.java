package com.ricefinance.backend.sync;

import com.ricefinance.backend.auth.CurrentUser;
import com.ricefinance.backend.sync.SyncDtos.ChangesResponse;
import com.ricefinance.backend.sync.SyncDtos.PushRequest;
import com.ricefinance.backend.sync.SyncDtos.PushResponse;
import com.ricefinance.backend.user.User;
import jakarta.validation.Valid;
import java.time.Instant;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sync")
public class SyncController {
    private final SyncService syncService;

    public SyncController(SyncService syncService) {
        this.syncService = syncService;
    }

    @GetMapping("/changes")
    ChangesResponse changes(
            @CurrentUser User user,
            @RequestParam(defaultValue = "1970-01-01T00:00:00Z")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant since
    ) {
        return syncService.changes(user, since);
    }

    @PostMapping("/push")
    PushResponse push(@CurrentUser User user, @Valid @RequestBody PushRequest request) {
        return syncService.push(user, request);
    }
}
