package com.ekipakis.task.client;

import com.ekipakis.task.exception.ExternalServiceException;
import com.ekipakis.task.exception.ResourceNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class WorkspaceClient {

    private final RestClient restClient;

    public WorkspaceClient(
            RestClient.Builder restClientBuilder) {

        this.restClient =
                restClientBuilder
                        .baseUrl(
                                "http://localhost:8082"
                        )
                        .build();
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

        } catch (HttpClientErrorException.NotFound exception) {

            throw new ResourceNotFoundException(
                    "Workspace bulunamadı."
            );

        } catch (RestClientException exception) {

            throw new ExternalServiceException(
                    "Workspace servisine şu anda ulaşılamıyor."
            );
        }
    }
}