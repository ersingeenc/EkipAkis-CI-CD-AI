package com.ekipakis.dashboard.dto;

public record WorkspaceMemberResponse(

        Long id,
        Long workspaceId,
        Long userId,
        String role

) {
}