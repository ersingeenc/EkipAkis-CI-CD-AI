package com.ekipakis.aiagent;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class TestRunnerTest {

    private HttpServer server;
    private URI endpoint;

    @BeforeEach
    void sunucuyuBaslat() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        endpoint = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/auth/login");
    }

    @AfterEach
    void sunucuyuKapat() {
        server.stop(0);
    }

    @Test
    void beklenenHataYanitiBasarilidir() throws Exception {
        server.createContext("/auth/login", exchange -> {
            String json = "{\"status\":400,\"path\":\"/auth/login\",\"validationErrors\":{\"email\":\"geçersiz\"}}";
            byte[] response = json.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(400, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();
        TestRunner runner = new TestRunner(endpoint);
        Scenario scenario = new Scenario("INVALID_EMAIL", "Hatalı e-posta", "hatali", "TestSifresi123");

        TestResult result = runner.run(scenario);

        assertTrue(result.passed());
        assertEquals(400, result.actualStatus());
    }

    @Test
    void beklenmeyenHttpKoduBasarisizdir() throws Exception {
        server.createContext("/auth/login", exchange -> {
            exchange.sendResponseHeaders(500, -1);
            exchange.close();
        });
        server.start();
        TestRunner runner = new TestRunner(endpoint);
        Scenario scenario = new Scenario("INVALID_EMAIL", "Hatalı e-posta", "hatali", "TestSifresi123");

        TestResult result = runner.run(scenario);

        assertFalse(result.passed());
        assertEquals(500, result.actualStatus());
    }
    @Test
    void ayniHttpKoduAmaHataliYanitBasarisizdir() throws Exception {
        server.createContext("/auth/login", exchange -> {
            byte[] response = "farklı hata".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(400, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();
        TestRunner runner = new TestRunner(endpoint);
        Scenario scenario = new Scenario("INVALID_EMAIL", "Hatalı e-posta", "hatali", "TestSifresi123");

        TestResult result = runner.run(scenario);

        assertFalse(result.passed());
        assertEquals(400, result.actualStatus());
    }
}
