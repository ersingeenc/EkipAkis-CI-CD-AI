package com.ekipakis.dashboard.service;

import com.ekipakis.dashboard.client.StatusClient;
import com.ekipakis.dashboard.client.TaskClient;
import com.ekipakis.dashboard.client.WorkspaceClient;
import com.ekipakis.dashboard.dto.*;
import com.ekipakis.dashboard.exception.DashboardAccessException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class DashboardService {

    private final WorkspaceClient workspaceClient;
    private final TaskClient taskClient;
    private final StatusClient statusClient;

    public DashboardService(
            WorkspaceClient workspaceClient,
            TaskClient taskClient,
            StatusClient statusClient) {

        this.workspaceClient =
                workspaceClient;

        this.taskClient =
                taskClient;

        this.statusClient =
                statusClient;
    }

    public DashboardSummaryResponse getWorkspaceSummary(
            Long workspaceId,
            Long userId,
            String role) {

        /*
         * Yönetici dışındaki kullanıcı
         * workspace üyesi olmak zorunda.
         */
        if (!"YONETICI".equals(role)) {

            boolean member =
                    workspaceClient.isMember(
                            workspaceId,
                            userId
                    );

            if (!member) {

                throw new DashboardAccessException(
                        "Bu workspace dashboard'una erişim yetkiniz yok."
                );
            }
        }

        List<WorkspaceMemberResponse> members =
                workspaceClient.getMembers(
                        workspaceId
                );

        List<TaskResponse> tasks =
                taskClient.getWorkspaceTasks(
                        workspaceId
                );

        List<WorkStatusResponse> statuses =
                statusClient.getWorkspaceStatuses(
                        workspaceId,
                        userId,
                        role
                );

        List<BlockerResponse> blockers =
                statusClient.getWorkspaceBlockers(
                        workspaceId,
                        userId,
                        role
                );

        int totalTaskCount =
                tasks.size();

        int todoTaskCount =
                (int) tasks.stream()
                        .filter(task ->
                                "TODO".equals(
                                        task.status()
                                )
                        )
                        .count();

        int inProgressTaskCount =
                (int) tasks.stream()
                        .filter(task ->
                                "IN_PROGRESS".equals(
                                        task.status()
                                )
                        )
                        .count();

        int doneTaskCount =
                (int) tasks.stream()
                        .filter(task ->
                                "DONE".equals(
                                        task.status()
                                )
                        )
                        .count();

        int myActiveTaskCount =
                (int) tasks.stream()
                        .filter(task ->
                                userId.equals(
                                        task.assignedUserId()
                                )
                        )
                        .filter(task ->
                                !"DONE".equals(
                                        task.status()
                                )
                        )
                        .count();

        int openBlockerCount =
                (int) blockers.stream()
                        .filter(blocker ->
                                "ACIK".equals(
                                        blocker.status()
                                )
                        )
                        .count();

        int solvingBlockerCount =
                (int) blockers.stream()
                        .filter(blocker ->
                                "COZULUYOR".equals(
                                        blocker.status()
                                )
                        )
                        .count();

        int resolvedBlockerCount =
                (int) blockers.stream()
                        .filter(blocker ->
                                "COZULDU".equals(
                                        blocker.status()
                                )
                        )
                        .count();

        LocalDate today =
                LocalDate.now();

        int todayStatusCount =
                (int) statuses.stream()
                        .filter(status ->
                                today.equals(
                                        status.statusDate()
                                )
                        )
                        .count();

        LocalDate sevenDaysLater =
                today.plusDays(7);

        List<TaskResponse> upcomingTasks =
                tasks.stream()
                        .filter(task ->
                                task.deadline() != null
                        )
                        .filter(task ->
                                !"DONE".equals(
                                        task.status()
                                )
                        )
                        .filter(task ->
                                !task.deadline()
                                        .isBefore(today)
                        )
                        .filter(task ->
                                !task.deadline()
                                        .isAfter(
                                                sevenDaysLater
                                        )
                        )
                        .sorted(
                                Comparator.comparing(
                                        TaskResponse::deadline
                                )
                        )
                        .toList();

        List<BlockerResponse> openBlockers =
                blockers.stream()
                        .filter(blocker ->
                                !"COZULDU".equals(
                                        blocker.status()
                                )
                        )
                        .toList();

        return new DashboardSummaryResponse(
                workspaceId,

                members.size(),

                totalTaskCount,
                todoTaskCount,
                inProgressTaskCount,
                doneTaskCount,

                myActiveTaskCount,

                openBlockerCount,
                solvingBlockerCount,
                resolvedBlockerCount,

                todayStatusCount,

                upcomingTasks,

                openBlockers
        );
    }
}