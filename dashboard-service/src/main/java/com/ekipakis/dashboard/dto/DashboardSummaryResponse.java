package com.ekipakis.dashboard.dto;

import java.util.List;

public record DashboardSummaryResponse(

        Long workspaceId,

        int memberCount,

        int totalTaskCount,
        int todoTaskCount,
        int inProgressTaskCount,
        int doneTaskCount,

        int myActiveTaskCount,

        int openBlockerCount,
        int solvingBlockerCount,
        int resolvedBlockerCount,

        int todayStatusCount,

        List<TaskResponse> upcomingTasks,

        List<BlockerResponse> openBlockers

) {
}