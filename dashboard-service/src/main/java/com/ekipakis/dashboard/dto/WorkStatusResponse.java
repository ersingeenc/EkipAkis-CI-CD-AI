package com.ekipakis.dashboard.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record WorkStatusResponse(

        Long id,
        Long userId,
        Long workspaceId,
        String yesterday,
        String today,
        LocalDate statusDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}