package com.ekipakis.status;

import com.ekipakis.status.client.WorkspaceClient;
import com.ekipakis.status.entity.Blocker;
import com.ekipakis.status.entity.WorkStatus;
import com.ekipakis.status.enums.BlockerStatus;
import com.ekipakis.status.repository.BlockerRepository;
import com.ekipakis.status.repository.WorkStatusRepository;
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
        properties = "spring.datasource.url=${TEST_DATABASE_URL:jdbc:postgresql://localhost:5432/ekipakis_status_test}")
class StatusIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private WorkStatusRepository statusRepository;

    @Autowired
    private BlockerRepository blockerRepository;

    @MockitoBean
    private WorkspaceClient workspaceClient;

    private final HttpClient client = HttpClient.newHttpClient();
    private final long workspaceId = ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_000_000_000L);

    @AfterEach
    void testVerileriniSil() {
        List<WorkStatus> statuses = statusRepository.findByWorkspaceIdOrderByStatusDateDesc(workspaceId);
        statusRepository.deleteAll(statuses);
        List<Blocker> blockers = blockerRepository.findByWorkspaceIdOrderByCreatedAtDesc(workspaceId);
        blockerRepository.deleteAll(blockers);
    }

    @Test
    void ayniGunIkinciDurumYeniKayitYerineGuncellemeYapar() throws Exception {
        when(workspaceClient.isMember(workspaceId, 2L)).thenReturn(true);
        String first = """
                {"workspaceId":%d,"yesterday":"Dün","today":"İlk çalışma"}
                """.formatted(workspaceId);
        String second = """
                {"workspaceId":%d,"yesterday":"Dün güncel","today":"Yeni çalışma"}
                """.formatted(workspaceId);

        assertEquals(200, request("POST", "/statuses", first).statusCode());
        assertEquals(200, request("POST", "/statuses", second).statusCode());

        List<WorkStatus> statuses = statusRepository.findByWorkspaceIdOrderByStatusDateDesc(workspaceId);
        assertEquals(1, statuses.size());
        assertEquals("Yeni çalışma", statuses.get(0).getToday());
        assertEquals("Dün güncel", statuses.get(0).getYesterday());
    }

    @Test
    void blockerOlusturulurVeCozulduOlarakKaydedilir() throws Exception {
        when(workspaceClient.isMember(workspaceId, 2L)).thenReturn(true);
        String json = """
                {"workspaceId":%d,"title":"Bağlantı sorunu","description":"Test açıklaması"}
                """.formatted(workspaceId);

        assertEquals(200, request("POST", "/blockers", json).statusCode());
        List<Blocker> blockers = blockerRepository.findByWorkspaceIdOrderByCreatedAtDesc(workspaceId);
        assertEquals(1, blockers.size());
        Long blockerId = blockers.get(0).getId();
        assertEquals(BlockerStatus.ACIK, blockers.get(0).getStatus());

        String statusJson = """
                {"status":"COZULDU"}
                """;
        assertEquals(200, request("PATCH", "/blockers/" + blockerId + "/status", statusJson).statusCode());
        Blocker updated = blockerRepository.findById(blockerId).orElseThrow();
        assertEquals(BlockerStatus.COZULDU, updated.getStatus());
        assertNotNull(updated.getResolvedAt());
    }

    @Test
    void uyeOlmayanDurumOlusturamaz() throws Exception {
        when(workspaceClient.isMember(workspaceId, 2L)).thenReturn(false);
        String json = """
                {"workspaceId":%d,"yesterday":"Dün","today":"Bugün"}
                """.formatted(workspaceId);

        assertEquals(403, request("POST", "/statuses", json).statusCode());
        assertTrue(statusRepository.findByWorkspaceIdOrderByStatusDateDesc(workspaceId).isEmpty());
    }

    @Test
    void bosDurumMetniReddedilir() throws Exception {
        String json = """
                {"workspaceId":%d,"yesterday":"Dün","today":""}
                """.formatted(workspaceId);

        assertEquals(400, request("POST", "/statuses", json).statusCode());
        verifyNoInteractions(workspaceClient);
    }

    private HttpResponse<String> request(String method, String path, String json) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .header("X-User-Id", "2")
                .header("X-User-Role", "UYE");
        if ("PATCH".equals(method)) {
            builder.method("PATCH", HttpRequest.BodyPublishers.ofString(json));
        } else {
            builder.POST(HttpRequest.BodyPublishers.ofString(json));
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
