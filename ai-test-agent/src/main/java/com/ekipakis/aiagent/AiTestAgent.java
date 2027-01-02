package com.ekipakis.aiagent;

import java.net.URI;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AiTestAgent {

    public static void main(String[] args) throws Exception {
        String reportLocation = System.getProperty("agent.report.path", "target/ai-test-report.json");
        Path reportPath = Path.of(reportLocation);
        List<TestResult> results = new ArrayList<>();
        String error = null;
        boolean success = false;

        try {
            String apiKey = System.getenv("GROQ_API_KEY");
            if (apiKey == null || apiKey.isBlank()) {
                throw new IllegalStateException("GROQ_API_KEY ortam değişkeni tanımlı değil.");
            }

            String model = System.getenv("GROQ_MODEL");
            if (model == null || model.isBlank()) {
                model = "openai/gpt-oss-20b";
            }

            String unknownEmail = "selenium-agent-" + UUID.randomUUID() + "@example.invalid";
            System.out.println("Groq test senaryoları oluşturuyor...");
            GroqClient groqClient = new GroqClient();
            String json = groqClient.generateScenarios(apiKey, model, unknownEmail);

            ScenarioValidator validator = new ScenarioValidator();
            List<Scenario> scenarios = validator.validate(json, unknownEmail);
            System.out.println("Üç senaryo doğrulandı. Giriş endpoint'i test ediliyor...");

            URI endpoint = URI.create("http://localhost:8080/auth/login");
            TestRunner runner = new TestRunner(endpoint);
            for (Scenario scenario : scenarios) {
                TestResult result = runner.run(scenario);
                results.add(result);
                String status = result.passed() ? "BAŞARILI" : "BAŞARISIZ";
                System.out.println(result.scenarioId() + " - " + status
                        + " (beklenen: " + result.expectedStatus()
                        + ", gelen: " + result.actualStatus() + ")");
            }
            success = results.size() == 3 && results.stream().allMatch(TestResult::passed);
            if (!success) {
                error = "En az bir senaryo başarısız oldu.";
            }
        } catch (Exception exception) {
            // Gizli anahtar veya servis yanıtı yanlışlıkla loglara yazılmasın.
            error = "Ajan çalışması tamamlanamadı: " + exception.getClass().getSimpleName();
            if (exception instanceof IllegalStateException || exception instanceof IllegalArgumentException) {
                error = exception.getMessage();
            }
            System.err.println(error);
        }

        ReportWriter reportWriter = new ReportWriter();
        reportWriter.write(reportPath, results, error, success);
        System.out.println("Rapor: " + reportPath.toAbsolutePath());

        if (!success) {
            throw new IllegalStateException("AI Agent aşaması başarısız.");
        }
        System.out.println("AI Agent aşaması başarılı.");
    }
}
