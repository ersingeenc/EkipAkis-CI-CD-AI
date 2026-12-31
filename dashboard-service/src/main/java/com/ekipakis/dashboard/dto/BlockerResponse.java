package com.ekipakis.dashboard.dto;

import java.time.LocalDateTime;

public record BlockerResponse(

        Long id,
        Long workspaceId,
        Long userId,
        Long taskId,
        String title,
        String description,
        String priority,
        String status,
        LocalDateTime createdAt,
        LocalDateTime resolvedAt

) {
}