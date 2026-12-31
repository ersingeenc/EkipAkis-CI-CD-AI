package com.ekipakis.task;

import com.ekipakis.task.client.WorkspaceClient;
import com.ekipakis.task.entity.Task;
import com.ekipakis.task.entity.TaskHistory;
import com.ekipakis.task.enums.TaskStatus;
import com.ekipakis.task.repository.TaskCommentRepository;
import com.ekipakis.task.repository.TaskHistoryRepository;
import com.ekipakis.task.repository.TaskRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=${TEST_DATABASE_URL:jdbc:postgresql://localhost:5432/ekipakis_task_test}")
class TaskIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TaskHistoryRepository historyRepository;

    @Autowired
    private TaskCommentRepository commentRepository;

    // Bu sınıfta workspace servisi taklit edilir; PostgreSQL gerçektir.
    @MockitoBean
    private WorkspaceClient workspaceClient;

    private final HttpClient client = HttpClient.newHttpClient();
    private final long workspaceId = ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_000_000_000L);

    @AfterEach
    void testVerileriniSil() {
        List<Task> tasks = taskRepository.findByWorkspaceId(workspaceId);
        for (Task task : tasks) {
            commentRepository.deleteAll(commentRepository.findByTaskIdOrderByCreatedAtAsc(task.getId()));
            historyRepository.deleteAll(historyRepository.findByTaskIdOrderByChangedAtDesc(task.getId()));
            taskRepository.delete(task);
        }
    }

    @Test
    void gorevOlusturulurVeDurumGecmiseKaydedilir() throws Exception {
        when(workspaceClient.isMember(workspaceId, 3L)).thenReturn(true);
        when(workspaceClient.isMember(workspaceId, 2L)).thenReturn(true);

        String json = """
                {"title":"Test görevi","description":"Test","workspaceId":%d,
                 "assignedUserId":2,"priority":"HIGH"}
                """.formatted(workspaceId);

        HttpResponse<String> createResponse = request("POST", "/tasks", json, "3", "UYE");
        assertEquals(200, createResponse.statusCode());

        List<Task> tasks = taskRepository.findByWorkspaceId(workspaceId);
        assertEquals(1, tasks.size());
        Task task = tasks.get(0);
        assertEquals("Test görevi", task.getTitle());
        assertEquals(TaskStatus.TODO, task.getStatus());
        assertEquals(2L, task.getAssignedUserId());

        HttpResponse<String> getResponse = request("GET", "/tasks/" + task.getId(), "", "2", "UYE");
        assertEquals(200, getResponse.statusCode());
        assertTrue(getResponse.body().contains("Test görevi"));

        String statusJson = """
                {"status":"DONE"}
                """;
        HttpResponse<String> statusResponse = request("PATCH", "/tasks/" + task.getId() + "/status", statusJson, "2", "UYE");
        assertEquals(200, statusResponse.statusCode());
        assertEquals(TaskStatus.DONE, taskRepository.findById(task.getId()).orElseThrow().getStatus());

        List<TaskHistory> history = historyRepository.findByTaskIdOrderByChangedAtDesc(task.getId());
        assertEquals(1, history.size());
        assertEquals(TaskStatus.TODO, history.get(0).getOldStatus());
        assertEquals(TaskStatus.DONE, history.get(0).getNewStatus());
    }

    @Test
    void uyeOlmayanKullaniciGorevOlusturamaz() throws Exception {
        when(workspaceClient.isMember(workspaceId, 3L)).thenReturn(false);
        String json = """
                {"title":"Test görevi","workspaceId":%d,"assignedUserId":2,"priority":"HIGH"}
                """.formatted(workspaceId);

        HttpResponse<String> response = request("POST", "/tasks", json, "3", "UYE");

        assertEquals(400, response.statusCode());
        assertTrue(taskRepository.findByWorkspaceId(workspaceId).isEmpty());
    }

    @Test
    void bosBaslikReddedilir() throws Exception {
        String json = """
                {"title":"","workspaceId":%d,"assignedUserId":2,"priority":"HIGH"}
                """.formatted(workspaceId);

        HttpResponse<String> response = request("POST", "/tasks", json, "3", "UYE");

        assertEquals(400, response.statusCode());
        assertTrue(taskRepository.findByWorkspaceId(workspaceId).isEmpty());
        verifyNoInteractions(workspaceClient);
    }

    @Test
    void bulunamayanGorevIcin404Doner() throws Exception {
        HttpResponse<String> response = request("GET", "/tasks/9223372036854775807", "", "3", "UYE");
        assertEquals(404, response.statusCode());
    }

    private HttpResponse<String> request(String method, String path, String json, String userId, String role)
            throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .header("X-User-Id", userId)
                .header("X-User-Role", role);

        if ("POST".equals(method)) {
            builder.POST(HttpRequest.BodyPublishers.ofString(json));
        } else if ("PATCH".equals(method)) {
            builder.method("PATCH", HttpRequest.BodyPublishers.ofString(json));
        } else {
            builder.GET();
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
