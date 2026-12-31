package com.ekipakis.dashboard;

import com.ekipakis.dashboard.client.StatusClient;
import com.ekipakis.dashboard.client.TaskClient;
import com.ekipakis.dashboard.client.WorkspaceClient;
import com.ekipakis.dashboard.dto.TaskResponse;
import com.ekipakis.dashboard.dto.WorkspaceMemberResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DashboardIntegrationTest {

    @LocalServerPort
    private int port;

    @MockitoBean
    private WorkspaceClient workspaceClient;

    @MockitoBean
    private TaskClient taskClient;

    @MockitoBean
    private StatusClient statusClient;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void uyeDashboardOzetiniGorur() throws Exception {
        WorkspaceMemberResponse member = new WorkspaceMemberResponse(1L, 1L, 2L, "UYE");
        TaskResponse task = new TaskResponse(1L, "Görev", null, 1L, 2L, 2L, "TODO", "HIGH", null, null);

        when(workspaceClient.isMember(1L, 2L)).thenReturn(true);
        when(workspaceClient.getMembers(1L)).thenReturn(List.of(member));
        when(taskClient.getWorkspaceTasks(1L)).thenReturn(List.of(task));
        when(statusClient.getWorkspaceStatuses(1L, 2L, "UYE")).thenReturn(List.of());
        when(statusClient.getWorkspaceBlockers(1L, 2L, "UYE")).thenReturn(List.of());

        HttpResponse<String> response = getSummary();

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"memberCount\":1"));
        assertTrue(response.body().contains("\"totalTaskCount\":1"));
        assertTrue(response.body().contains("\"todoTaskCount\":1"));
    }

    @Test
    void uyeOlmayanKullaniciDashboardGoremez() throws Exception {
        when(workspaceClient.isMember(1L, 2L)).thenReturn(false);

        HttpResponse<String> response = getSummary();

        assertEquals(403, response.statusCode());
        verifyNoInteractions(taskClient, statusClient);
    }

    private HttpResponse<String> getSummary() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/dashboard/workspace/1"))
                .header("X-User-Id", "2")
                .header("X-User-Role", "UYE")
                .GET()
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
