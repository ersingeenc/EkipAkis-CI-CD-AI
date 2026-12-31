package com.ekipakis.auth;

import com.ekipakis.auth.entity.User;
import com.ekipakis.auth.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=${TEST_DATABASE_URL:jdbc:postgresql://localhost:5432/ekipakis_auth_test}")
class AuthIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final HttpClient client = HttpClient.newHttpClient();
    private final String email = "test-" + UUID.randomUUID() + "@example.com";

    @AfterEach
    void testKullanicisiniSil() {
        userRepository.findByEmail(email).ifPresent(userRepository::delete);
    }

    @Test
    void kayitVeGirisBirlikteCalisir() throws Exception {
        String kayit = """
                {"name":"Test Kullanıcı","email":"%s","password":"sifre123"}
                """.formatted(email);

        HttpResponse<String> kayitCevabi = post("/auth/register", kayit);
        assertEquals(200, kayitCevabi.statusCode());

        User user = userRepository.findByEmail(email).orElseThrow();
        assertTrue(passwordEncoder.matches("sifre123", user.getPassword()));
        assertNotEquals("sifre123", user.getPassword());
        assertEquals("UYE", user.getRole().name());

        String giris = """
                {"email":"%s","password":"sifre123"}
                """.formatted(email);
        HttpResponse<String> girisCevabi = post("/auth/login", giris);
        assertEquals(200, girisCevabi.statusCode());
        assertTrue(girisCevabi.body().contains("token"));
    }

    @Test
    void ayniEpostaTekrarKaydedilemez() throws Exception {
        String kayit = """
                {"name":"Test Kullanıcı","email":"%s","password":"sifre123"}
                """.formatted(email);

        assertEquals(200, post("/auth/register", kayit).statusCode());
        assertEquals(400, post("/auth/register", kayit).statusCode());
    }

    @Test
    void hataliSifreIleGirisReddedilir() throws Exception {
        String kayit = """
                {"name":"Test Kullanıcı","email":"%s","password":"sifre123"}
                """.formatted(email);
        assertEquals(200, post("/auth/register", kayit).statusCode());

        String giris = """
                {"email":"%s","password":"yanlis"}
                """.formatted(email);
        assertEquals(401, post("/auth/login", giris).statusCode());
    }

    @Test
    void gecersizKayitReddedilir() throws Exception {
        String kayit = """
                {"name":"","email":"gecersiz","password":"123"}
                """;
        assertEquals(400, post("/auth/register", kayit).statusCode());
    }

    private HttpResponse<String> post(String path, String json) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
