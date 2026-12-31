package com.ekipakis.status.controller;

import com.ekipakis.status.dto.CreateBlockerRequest;
import com.ekipakis.status.dto.UpdateBlockerStatusRequest;
import com.ekipakis.status.entity.Blocker;
import com.ekipakis.status.enums.BlockerStatus;
import com.ekipakis.status.service.BlockerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/blockers")
public class BlockerController {

    private final BlockerService blockerService;

    public BlockerController(
            BlockerService blockerService) {

        this.blockerService =
                blockerService;
    }

    @PostMapping
    public ResponseEntity<Blocker> create(
            @RequestHeader("X-User-Id")
            Long userId,

            @RequestHeader("X-User-Role")
            String role,

            @Valid
            @RequestBody
            CreateBlockerRequest request) {

        return ResponseEntity.ok(
                blockerService.create(
                        request,
                        userId,
                        role
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Blocker> getById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                blockerService.getById(id)
        );
    }

    @GetMapping("/workspace/{workspaceId}")
    public ResponseEntity<List<Blocker>> getByWorkspace(
            @PathVariable Long workspaceId,

            @RequestHeader("X-User-Id")
            Long userId,

            @RequestHeader("X-User-Role")
            String role) {

        return ResponseEntity.ok(
                blockerService.getByWorkspace(
                        workspaceId,
                        userId,
                        role
                )
        );
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Blocker>> getByUser(
            @PathVariable Long userId,

            @RequestHeader("X-User-Id")
            Long requesterId,

            @RequestHeader("X-User-Role")
            String role) {

        return ResponseEntity.ok(
                blockerService.getByUser(
                        userId,
                        requesterId,
                        role
                )
        );
    }

    @GetMapping(
            "/workspace/{workspaceId}/status/{status}"
    )
    public ResponseEntity<List<Blocker>>
    getByWorkspaceAndStatus(
            @PathVariable Long workspaceId,
            @PathVariable BlockerStatus status,

            @RequestHeader("X-User-Id")
            Long userId,

            @RequestHeader("X-User-Role")
            String role) {

        return ResponseEntity.ok(
                blockerService
                        .getByWorkspaceAndStatus(
                                workspaceId,
                                status,
                                userId,
                                role
                        )
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Blocker> updateStatus(
            @PathVariable Long id,

            @RequestHeader("X-User-Id")
            Long userId,

            @RequestHeader("X-User-Role")
            String role,

            @Valid
            @RequestBody
            UpdateBlockerStatusRequest request) {

        return ResponseEntity.ok(
                blockerService.updateStatus(
                        id,
                        request.getStatus(),
                        userId,
                        role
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

        blockerService.delete(
                id,
                userId,
                role
        );

        return ResponseEntity
                .noContent()
                .build();
    }
}