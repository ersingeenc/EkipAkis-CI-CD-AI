package com.ekipakis.dashboard.service;

import com.ekipakis.dashboard.client.StatusClient;
import com.ekipakis.dashboard.client.TaskClient;
import com.ekipakis.dashboard.client.WorkspaceClient;
import com.ekipakis.dashboard.dto.BlockerResponse;
import com.ekipakis.dashboard.dto.DashboardSummaryResponse;
import com.ekipakis.dashboard.dto.TaskResponse;
import com.ekipakis.dashboard.dto.WorkStatusResponse;
import com.ekipakis.dashboard.dto.WorkspaceMemberResponse;
import com.ekipakis.dashboard.exception.DashboardAccessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private WorkspaceClient workspaceClient;

    @Mock
    private TaskClient taskClient;

    @Mock
    private StatusClient statusClient;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void uyeOlmayanKisiDashboardGoremez() {
        when(workspaceClient.isMember(1L, 2L)).thenReturn(false);

        assertThrows(DashboardAccessException.class,
                () -> dashboardService.getWorkspaceSummary(1L, 2L, "UYE"));

        verifyNoInteractions(taskClient, statusClient);
        verify(workspaceClient, never()).getMembers(anyLong());
    }

    @Test
    void dashboardOzetBilgileriniHesaplar() {
        LocalDate today = LocalDate.now();

        WorkspaceMemberResponse member = new WorkspaceMemberResponse(1L, 1L, 2L, "UYE");
        List<WorkspaceMemberResponse> members = List.of(member);

        TaskResponse task1 = new TaskResponse(
                1L, "Görev 1", null, 1L, 2L, 2L, "TODO", "HIGH", today.plusDays(7), null);
        TaskResponse task2 = new TaskResponse(
                2L, "Görev 2", null, 1L, 2L, 2L, "DONE", "HIGH", today, null);
        TaskResponse task3 = new TaskResponse(
                3L, "Görev 3", null, 1L, 3L, 2L, "IN_PROGRESS", "HIGH", today.minusDays(1), null);
        TaskResponse task4 = new TaskResponse(
                4L, "Görev 4", null, 1L, 2L, 2L, "TODO", "HIGH", today.plusDays(1), null);
        List<TaskResponse> tasks = List.of(task1, task2, task3, task4);

        WorkStatusResponse workStatus = new WorkStatusResponse(
                1L, 2L, 1L, "Dün", "Bugün", today, null, null);
        List<WorkStatusResponse> statuses = List.of(workStatus);

        BlockerResponse openBlocker = new BlockerResponse(
                1L, 1L, 2L, null, "Sorun", null, "ORTA", "ACIK", null, null);
        BlockerResponse resolvedBlocker = new BlockerResponse(
                2L, 1L, 2L, null, "Çözüldü", null, "ORTA", "COZULDU", null, null);
        List<BlockerResponse> blockers = List.of(openBlocker, resolvedBlocker);

        when(workspaceClient.isMember(1L, 2L)).thenReturn(true);
        when(workspaceClient.getMembers(1L)).thenReturn(members);
        when(taskClient.getWorkspaceTasks(1L)).thenReturn(tasks);
        when(statusClient.getWorkspaceStatuses(1L, 2L, "UYE")).thenReturn(statuses);
        when(statusClient.getWorkspaceBlockers(1L, 2L, "UYE")).thenReturn(blockers);

        DashboardSummaryResponse result = dashboardService.getWorkspaceSummary(1L, 2L, "UYE");

        assertEquals(1, result.memberCount());
        assertEquals(4, result.totalTaskCount());
        assertEquals(2, result.todoTaskCount());
        assertEquals(1, result.inProgressTaskCount());
        assertEquals(1, result.doneTaskCount());
        assertEquals(2, result.myActiveTaskCount());
        assertEquals(1, result.todayStatusCount());
        assertEquals(1, result.openBlockerCount());
        assertEquals(1, result.resolvedBlockerCount());
        assertEquals(2, result.upcomingTasks().size());
        assertEquals(4L, result.upcomingTasks().get(0).id());
        assertEquals(1L, result.upcomingTasks().get(1).id());
        assertEquals(1, result.openBlockers().size());
    }
}
