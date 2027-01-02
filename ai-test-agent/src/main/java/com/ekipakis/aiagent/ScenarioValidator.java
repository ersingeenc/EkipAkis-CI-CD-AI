package com.ekipakis.aiagent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ScenarioValidator {

    private final ObjectMapper mapper = new ObjectMapper();

    public List<Scenario> validate(String json, String unknownEmail) throws Exception {
        JsonNode root = mapper.readTree(json);
        if (root == null || !root.isObject()) {
            throw new IllegalArgumentException("Yapay zekâ yanıtı JSON nesnesi değil.");
        }
        JsonNode items = root.get("scenarios");
        if (items == null || !items.isArray() || items.size() != 3) {
            throw new IllegalArgumentException("Tam olarak üç senaryo gerekli.");
        }

        List<Scenario> scenarios = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        for (JsonNode item : items) {
            if (!item.isObject()) {
                throw new IllegalArgumentException("Senaryo nesne biçiminde olmalı.");
            }
            String id = readText(item, "id");
            String description = readText(item, "description");
            String email = readText(item, "email");
            String password = readText(item, "password");

            if (description.isBlank() || description.length() > 150) {
                throw new IllegalArgumentException("Senaryo açıklaması geçersiz.");
            }
            if (!ids.add(id)) {
                throw new IllegalArgumentException("Aynı senaryo iki kez üretildi.");
            }
            if (id.equals("INVALID_EMAIL")) {
                if (!email.matches("[a-z]{3,20}") || !password.equals("TestSifresi123")) {
                    throw new IllegalArgumentException("Geçersiz e-posta senaryosu kurallara uymuyor.");
                }
            } else if (id.equals("EMPTY_PASSWORD")) {
                if (!email.equals("test@example.invalid") || !password.isEmpty()) {
                    throw new IllegalArgumentException("Boş şifre senaryosu kurallara uymuyor.");
                }
            } else if (id.equals("UNKNOWN_ACCOUNT")) {
                if (!email.equals(unknownEmail) || !password.equals("TestSifresi123")) {
                    throw new IllegalArgumentException("Bilinmeyen hesap senaryosu kurallara uymuyor.");
                }
            } else {
                throw new IllegalArgumentException("İzin verilmeyen senaryo: " + id);
            }
            scenarios.add(new Scenario(id, description, email, password));
        }

        if (!ids.equals(Set.of("INVALID_EMAIL", "EMPTY_PASSWORD", "UNKNOWN_ACCOUNT"))) {
            throw new IllegalArgumentException("Gerekli senaryoların tamamı üretilmedi.");
        }
        return scenarios;
    }

    private String readText(JsonNode item, String field) {
        JsonNode value = item.get(field);
        if (value == null || !value.isTextual()) {
            throw new IllegalArgumentException("Eksik veya hatalı alan: " + field);
        }
        return value.asText();
    }
}
