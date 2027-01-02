package com.ekipakis.aiagent;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;

public class ReportWriter {

    public void write(Path path, List<TestResult> results, String error, boolean success) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode report = mapper.createObjectNode();
        report.put("date", OffsetDateTime.now().toString());
        report.put("success", success);
        report.put("scenarioCount", results.size());
        if (error != null) {
            report.put("error", error);
        }
        ArrayNode resultNodes = report.putArray("results");
        for (TestResult result : results) {
            ObjectNode item = resultNodes.addObject();
            item.put("scenarioId", result.scenarioId());
            item.put("description", result.description());
            item.put("expectedStatus", result.expectedStatus());
            item.put("actualStatus", result.actualStatus());
            item.put("passed", result.passed());
            item.put("message", result.message());
        }
        Files.createDirectories(path.getParent());
        mapper.writerWithDefaultPrettyPrinter().writeValue(path.toFile(), report);
    }
}
