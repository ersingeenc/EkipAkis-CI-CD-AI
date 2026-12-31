package com.ekipakis.status.controller;

import com.ekipakis.status.dto.CreateStatusRequest;
import com.ekipakis.status.entity.WorkStatus;
import com.ekipakis.status.service.StatusService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/statuses")
public class StatusController {

    private final StatusService statusService;

    public StatusController(
            StatusService statusService) {

        this.statusService = statusService;
    }

    @PostMapping
    public ResponseEntity<WorkStatus> create(
            @RequestHeader("X-User-Id")
            Long userId,

            @RequestHeader("X-User-Role")
            String role,

            @Valid
            @RequestBody
            CreateStatusRequest request) {

        return ResponseEntity.ok(
                statusService.create(
                        request,
                        userId,
                        role
                )
        );
    }

    @GetMapping
    public ResponseEntity<List<WorkStatus>> getAll(
            @RequestHeader("X-User-Role")
            String role) {

        return ResponseEntity.ok(
                statusService.getAll(role)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkStatus> getById(
            @PathVariable Long id,

            @RequestHeader("X-User-Id")
            Long userId,

            @RequestHeader("X-User-Role")
            String role) {

        return ResponseEntity.ok(
                statusService.getById(
                        id,
                        userId,
                        role
                )
        );
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<WorkStatus>> getByUser(
            @PathVariable Long userId,

            @RequestHeader("X-User-Id")
            Long requesterId,

            @RequestHeader("X-User-Role")
            String role) {

        return ResponseEntity.ok(
                statusService.getByUser(
                        userId,
                        requesterId,
                        role
                )
        );
    }

    @GetMapping("/workspace/{workspaceId}")
    public ResponseEntity<List<WorkStatus>> getByWorkspace(
            @PathVariable Long workspaceId,

            @RequestHeader("X-User-Id")
            Long requesterId,

            @RequestHeader("X-User-Role")
            String role) {

        return ResponseEntity.ok(
                statusService.getByWorkspace(
                        workspaceId,
                        requesterId,
                        role
                )
        );
    }

    @GetMapping(
            "/workspace/{workspaceId}/user/{userId}"
    )
    public ResponseEntity<List<WorkStatus>>
    getUserStatuses(
            @PathVariable Long workspaceId,
            @PathVariable Long userId,

            @RequestHeader("X-User-Id")
            Long requesterId,

            @RequestHeader("X-User-Role")
            String role) {

        return ResponseEntity.ok(
                statusService
                        .getUserStatusesInWorkspace(
                                workspaceId,
                                userId,
                                requesterId,
                                role
                        )
        );
    }

    @GetMapping(
            "/workspace/{workspaceId}/user/{userId}/latest"
    )
    public ResponseEntity<WorkStatus> getLatest(
            @PathVariable Long workspaceId,
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                statusService.getLatestStatus(
                        workspaceId,
                        userId
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,

            @RequestHeader("X-User-Id")
            Long userId,

            @RequestHeader("X-User-Role")
            String role) {

        statusService.delete(
                id,
                userId,
                role
        );

        return ResponseEntity
                .noContent()
                .build();
    }
}