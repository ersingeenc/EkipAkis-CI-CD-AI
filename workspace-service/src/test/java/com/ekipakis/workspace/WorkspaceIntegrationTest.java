package com.ekipakis.workspace;

import com.ekipakis.workspace.entity.Workspace;
import com.ekipakis.workspace.entity.WorkspaceMember;
import com.ekipakis.workspace.entity.WorkspaceRole;
import com.ekipakis.workspace.repository.WorkspaceMemberRepository;
import com.ekipakis.workspace.repository.WorkspaceRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=${TEST_DATABASE_URL:jdbc:postgresql://localhost:5432/ekipakis_workspace_test}")
class WorkspaceIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private WorkspaceRepository workspaceRepository;

    @Autowired
    private WorkspaceMemberRepository memberRepository;

    private final HttpClient client = HttpClient.newHttpClient();
    private final long ownerId = ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_000_000_000L);

    @AfterEach
    void testVerileriniSil() {
        List<Workspace> workspaces = workspaceRepository.findByOwnerId(ownerId);
        for (Workspace workspace : workspaces) {
            List<WorkspaceMember> members = memberRepository.findByWorkspaceId(workspace.getId());
            memberRepository.deleteAll(members);
            workspaceRepository.delete(workspace);
        }
    }

    @Test
    void workspaceOlusturmaVeUyeEkleme() throws Exception {
        String json = """
                {"name":"Test ekibi","description":"Entegrasyon testi","ownerId":%d}
                """.formatted(ownerId);

        HttpResponse<String> createResponse = post("/workspaces", json);
        assertEquals(200, createResponse.statusCode());

        List<Workspace> workspaces = workspaceRepository.findByOwnerId(ownerId);
        assertEquals(1, workspaces.size());
        Long workspaceId = workspaces.get(0).getId();

        WorkspaceMember owner = memberRepository
                .findByWorkspaceIdAndUserId(workspaceId, ownerId).orElseThrow();
        assertEquals(WorkspaceRole.SAHIP, owner.getRole());

        String memberJson = """
                {"userId":42,"role":"UYE"}
                """;
        assertEquals(200, post("/workspaces/" + workspaceId + "/members", memberJson).statusCode());
        assertTrue(memberRepository.existsByWorkspaceIdAndUserId(workspaceId, 42L));
        assertEquals(400, post("/workspaces/" + workspaceId + "/members", memberJson).statusCode());

        HttpResponse<String> existsResponse = get("/workspaces/" + workspaceId + "/members/42/exists");
        assertEquals(200, existsResponse.statusCode());
        assertEquals("true", existsResponse.body());
    }

    @Test
    void gecersizWorkspaceReddedilir() throws Exception {
        String json = """
                {"name":"","ownerId":1}
                """;
        assertEquals(400, post("/workspaces", json).statusCode());
    }

    @Test
    void olmayanWorkspaceIcin404Doner() throws Exception {
        assertEquals(404, get("/workspaces/9223372036854775807").statusCode());
    }

    private HttpResponse<String> post(String path, String json) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .GET()
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
