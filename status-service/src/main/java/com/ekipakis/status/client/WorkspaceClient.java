package com.ekipakis.status.client;

import com.ekipakis.status.exception.ExternalServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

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
                    "Workspace servisine şu anda ulaşılamıyor."
            );
        }
    }
}