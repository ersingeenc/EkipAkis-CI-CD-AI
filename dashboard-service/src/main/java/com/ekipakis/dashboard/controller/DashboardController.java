package com.ekipakis.dashboard.controller;

import com.ekipakis.dashboard.dto.DashboardSummaryResponse;
import com.ekipakis.dashboard.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(
            DashboardService dashboardService) {

        this.dashboardService =
                dashboardService;
    }

    @GetMapping("/workspace/{workspaceId}")
    public ResponseEntity<DashboardSummaryResponse>
    getWorkspaceSummary(
            @PathVariable Long workspaceId,

            @RequestHeader("X-User-Id")
            Long userId,

            @RequestHeader("X-User-Role")
            String role) {

        return ResponseEntity.ok(
                dashboardService
                        .getWorkspaceSummary(
                                workspaceId,
                                userId,
                                role
                        )
        );
    }
}