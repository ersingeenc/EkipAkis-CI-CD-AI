package com.ekipakis.dashboard.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(

        Long id,
        String title,
        String description,
        Long workspaceId,
        Long assignedUserId,
        Long createdByUserId,
        String status,
        String priority,
        LocalDate deadline,
        LocalDateTime createdAt

) {
}