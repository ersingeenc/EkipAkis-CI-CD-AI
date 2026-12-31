package com.ekipakis.task;

import com.ekipakis.task.client.WorkspaceClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

// Bu test gerçek Workspace Service'e HTTP isteği gönderir.
// Ayrı olarak çalıştırılır: KURULUM.md dosyasına bakın.
@EnabledIfEnvironmentVariable(named = "EKIPAKIS_WORKSPACE_TEST", matches = "true")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = "spring.datasource.url=${TEST_DATABASE_URL:jdbc:postgresql://localhost:5432/ekipakis_task_test}")
class TaskWorkspaceIntegrationTest {

    @Autowired
    private WorkspaceClient workspaceClient;

    @Test
    void gercekWorkspaceServisindeUyeVeUyeOlmayanSorgulanir() {
        String workspaceValue = System.getenv("EKIPAKIS_WORKSPACE_ID");
        String memberValue = System.getenv("EKIPAKIS_MEMBER_ID");
        String nonMemberValue = System.getenv("EKIPAKIS_NON_MEMBER_ID");

        assertNotNull(workspaceValue, "EKIPAKIS_WORKSPACE_ID tanımlanmalı");
        assertNotNull(memberValue, "EKIPAKIS_MEMBER_ID tanımlanmalı");
        assertNotNull(nonMemberValue, "EKIPAKIS_NON_MEMBER_ID tanımlanmalı");

        Long workspaceId = Long.valueOf(workspaceValue);
        Long memberId = Long.valueOf(memberValue);
        Long nonMemberId = Long.valueOf(nonMemberValue);

        assertNotEquals(memberId, nonMemberId);
        assertTrue(workspaceClient.isMember(workspaceId, memberId));
        assertFalse(workspaceClient.isMember(workspaceId, nonMemberId));
    }
}
