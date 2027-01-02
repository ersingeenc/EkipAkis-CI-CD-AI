package com.ekipakis.aiagent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class GroqClient {

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();
    private final ObjectMapper mapper = new ObjectMapper();

    public String generateScenarios(String apiKey, String model, String unknownEmail) throws Exception {
        String prompt = """
                EkipAkış uygulamasının POST /auth/login endpoint'i için JSON üret.
                Yalnızca bu üç olumsuz senaryo olsun, her biri tam bir kez:
                INVALID_EMAIL: email 3-20 arası küçük İngilizce harften oluşan,
                @ içermeyen bir metin; password tam olarak TestSifresi123.
                EMPTY_PASSWORD: email tam olarak test@example.invalid; password boş metin.
                UNKNOWN_ACCOUNT: email tam olarak %s; password tam olarak TestSifresi123.
                Her senaryoda id, description, email ve password alanları metin olsun.
                description Türkçe, kısa ve en fazla 150 karakter olsun.
                Biçim: {"scenarios":[{"id":"...","description":"...","email":"...","password":"..."}]}
                Başka senaryo, kod veya açıklama ekleme.
                """.formatted(unknownEmail);

        ObjectNode body = mapper.createObjectNode();
        body.put("model", model);
        body.put("temperature", 0);
        body.put("max_completion_tokens", 2048);
        body.put("reasoning_format", "hidden");
        body.putObject("response_format").put("type", "json_object");
        ArrayNode messages = body.putArray("messages");
        ObjectNode message = messages.addObject();
        message.put("role", "user");
        message.put("content", prompt);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.groq.com/openai/v1/chat/completions"))
                .timeout(Duration.ofSeconds(90))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Groq isteği başarısız. HTTP " + response.statusCode());
        }

        JsonNode root = mapper.readTree(response.body());
        JsonNode content = root.path("choices").path(0).path("message").path("content");
        if (!content.isTextual() || content.asText().isBlank()) {
            throw new IllegalStateException("Groq geçerli bir senaryo yanıtı döndürmedi.");
        }
        return content.asText();
    }
}
