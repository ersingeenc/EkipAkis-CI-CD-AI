package com.ekipakis.dashboard.client;

import com.ekipakis.dashboard.dto.WorkspaceMemberResponse;
import com.ekipakis.dashboard.exception.ExternalServiceException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
public class WorkspaceClient {

    private final RestClient restClient;

    public WorkspaceClient(
            @Value("${WORKSPACE_SERVICE_URL:http://localhost:8082}") String serviceUrl) {

        this.restClient =
                RestClient.create(
                        serviceUrl
                );
    }

    public boolean isMember(
            Long workspaceId,
            Long userId) {

        try {

            Boolean result =
                    restClient
                            .get()
                            .uri(
                                    "/workspaces/{workspaceId}/members/{userId}/exists",
                                    workspaceId,
                                    userId
                            )
                            .retrieve()
                            .body(Boolean.class);

            return Boolean.TRUE.equals(result);

        } catch (RestClientException exception) {

            throw new ExternalServiceException(
                    "Workspace servisine ulaşılamıyor."
            );
        }
    }

    public List<WorkspaceMemberResponse> getMembers(
            Long workspaceId) {

        try {

            return restClient
                    .get()
                    .uri(
                            "/workspaces/{workspaceId}/members",
                            workspaceId
                    )
                    .retrieve()
                    .body(
                            new ParameterizedTypeReference<
                                    List<WorkspaceMemberResponse>
                                    >() {
                            }
                    );

        } catch (RestClientException exception) {

            throw new ExternalServiceException(
                    "Workspace üyeleri alınamadı."
            );
        }
    }
}