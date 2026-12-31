package com.ekipakis.dashboard.client;

import com.ekipakis.dashboard.dto.BlockerResponse;
import com.ekipakis.dashboard.dto.WorkStatusResponse;
import com.ekipakis.dashboard.exception.ExternalServiceException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
public class StatusClient {

    private final RestClient restClient;

    public StatusClient(
            @Value("${STATUS_SERVICE_URL:http://localhost:8084}") String serviceUrl) {

        this.restClient =
                RestClient.create(
                        serviceUrl
                );
    }

    public List<WorkStatusResponse> getWorkspaceStatuses(
            Long workspaceId,
            Long userId,
            String role) {

        try {

            return restClient
                    .get()
                    .uri(
                            "/statuses/workspace/{workspaceId}",
                            workspaceId
                    )
                    .header(
                            "X-User-Id",
                            userId.toString()
                    )
                    .header(
                            "X-User-Role",
                            role
                    )
                    .retrieve()
                    .body(
                            new ParameterizedTypeReference<
                                    List<WorkStatusResponse>
                                    >() {
                            }
                    );

        } catch (RestClientException exception) {

            throw new ExternalServiceException(
                    "Status servisine ulaşılamıyor."
            );
        }
    }

    public List<BlockerResponse> getWorkspaceBlockers(
            Long workspaceId,
            Long userId,
            String role) {

        try {

            return restClient
                    .get()
                    .uri(
                            "/blockers/workspace/{workspaceId}",
                            workspaceId
                    )
                    .header(
                            "X-User-Id",
                            userId.toString()
                    )
                    .header(
                            "X-User-Role",
                            role
                    )
                    .retrieve()
                    .body(
                            new ParameterizedTypeReference<
                                    List<BlockerResponse>
                                    >() {
                            }
                    );

        } catch (RestClientException exception) {

            throw new ExternalServiceException(
                    "Blocker verileri alınamadı."
            );
        }
    }
}