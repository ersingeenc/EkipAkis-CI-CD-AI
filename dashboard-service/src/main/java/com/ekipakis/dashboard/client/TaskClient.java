package com.ekipakis.dashboard.client;

import com.ekipakis.dashboard.dto.TaskResponse;
import com.ekipakis.dashboard.exception.ExternalServiceException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
public class TaskClient {

    private final RestClient restClient;

    public TaskClient(
            @Value("${TASK_SERVICE_URL:http://localhost:8083}") String serviceUrl) {

        this.restClient =
                RestClient.create(
                        serviceUrl
                );
    }

    public List<TaskResponse> getWorkspaceTasks(
            Long workspaceId) {

        try {

            return restClient
                    .get()
                    .uri(
                            "/tasks/workspace/{workspaceId}",
                            workspaceId
                    )
                    .retrieve()
                    .body(
                            new ParameterizedTypeReference<
                                    List<TaskResponse>
                                    >() {
                            }
                    );

        } catch (RestClientException exception) {

            throw new ExternalServiceException(
                    "Task servisine ulaşılamıyor."
            );
        }
    }
}