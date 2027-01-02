package com.ekipakis.aiagent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class TestRunner {

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper mapper = new ObjectMapper();
    private final URI endpoint;

    public TestRunner(URI endpoint) {
        this.endpoint = endpoint;
    }

    public TestResult run(Scenario scenario) throws Exception {
        int expectedStatus;
        if (scenario.id().equals("UNKNOWN_ACCOUNT")) {
            expectedStatus = 401;
        } else {
            expectedStatus = 400;
        }

        ObjectNode body = mapper.createObjectNode();
        body.put("email", scenario.email());
        body.put("password", scenario.password());

        HttpRequest request = HttpRequest.newBuilder()
                .uri(endpoint)
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        boolean statusCorrect = response.statusCode() == expectedStatus;
        boolean bodyCorrect = false;
        if (statusCorrect) {
            try {
                JsonNode result = mapper.readTree(response.body());
                if (result != null && result.path("status").asInt(-1) == expectedStatus
                        && result.path("path").asText().equals("/auth/login")) {
                    if (scenario.id().equals("INVALID_EMAIL")) {
                        bodyCorrect = result.path("validationErrors").path("email").isTextual();
                    } else if (scenario.id().equals("EMPTY_PASSWORD")) {
                        bodyCorrect = result.path("validationErrors").path("password").isTextual();
                    } else {
                        bodyCorrect = result.path("error").asText().equals("Unauthorized");
                    }
                }
            } catch (Exception ignored) {
                bodyCorrect = false;
            }
        }

        boolean passed = statusCorrect && bodyCorrect;
        String message = passed ? "Beklenen yanıt alındı." : "HTTP durumu veya yanıt içeriği beklenenden farklı.";
        return new TestResult(scenario.id(), scenario.description(), expectedStatus,
                response.statusCode(), passed, message);
    }
}
