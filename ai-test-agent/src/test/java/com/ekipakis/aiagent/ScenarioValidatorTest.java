package com.ekipakis.aiagent;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ScenarioValidatorTest {

    private final ScenarioValidator validator = new ScenarioValidator();
    private final String unknownEmail = "agent-unique@example.invalid";

    @Test
    void kurallaraUygunUcSenaryoKabulEdilir() throws Exception {
        String json = """
                {"scenarios":[
                  {"id":"INVALID_EMAIL","description":"Hatalı e-posta","email":"hatali","password":"TestSifresi123"},
                  {"id":"EMPTY_PASSWORD","description":"Boş şifre","email":"test@example.invalid","password":""},
                  {"id":"UNKNOWN_ACCOUNT","description":"Bilinmeyen hesap","email":"agent-unique@example.invalid","password":"TestSifresi123"}
                ]}
                """;
        List<Scenario> scenarios = validator.validate(json, unknownEmail);
        assertEquals(3, scenarios.size());
        assertEquals("INVALID_EMAIL", scenarios.get(0).id());
    }

    @Test
    void izinVerilmeyenSenaryoReddedilir() {
        String json = """
                {"scenarios":[
                  {"id":"INVALID_EMAIL","description":"Hatalı","email":"hatali","password":"TestSifresi123"},
                  {"id":"EMPTY_PASSWORD","description":"Boş","email":"test@example.invalid","password":""},
                  {"id":"DELETE_DATA","description":"İzinsiz","email":"a","password":""}
                ]}
                """;
        assertThrows(IllegalArgumentException.class, () -> validator.validate(json, unknownEmail));
    }

    @Test
    void gercekHesapKullanilmasinaIzinVerilmez() {
        String json = """
                {"scenarios":[
                  {"id":"INVALID_EMAIL","description":"Hatalı","email":"hatali","password":"TestSifresi123"},
                  {"id":"EMPTY_PASSWORD","description":"Boş","email":"test@example.invalid","password":""},
                  {"id":"UNKNOWN_ACCOUNT","description":"Bilinmeyen","email":"user@example.com","password":"TestSifresi123"}
                ]}
                """;
        assertThrows(IllegalArgumentException.class, () -> validator.validate(json, unknownEmail));
    }

    @Test
    void eksikSenaryolarReddedilir() {
        String json = "{\"scenarios\":[]}";
        assertThrows(IllegalArgumentException.class, () -> validator.validate(json, unknownEmail));
    }
}
