package com.ekipakis.e2e.tests;

import com.ekipakis.e2e.pages.LoginPage;
import com.ekipakis.e2e.pages.RegisterPage;
import com.ekipakis.e2e.pages.TasksPage;
import com.ekipakis.e2e.pages.WorkspacePage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EkipAkisE2ETest {

    private WebDriver driver;
    private WebDriverWait wait;
    private String baseUrl;

    @BeforeEach
    void tarayiciyiAc() {
        baseUrl = System.getenv("E2E_BASE_URL");
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "http://localhost:5173";
        }

        ChromeOptions options = new ChromeOptions();
        if ("true".equalsIgnoreCase(System.getenv("E2E_HEADLESS"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1440,900");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @AfterEach
    void tarayiciyiKapat() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void kullaniciKayitOlupGirisYapabilir() {
        String email = "selenium-" + UUID.randomUUID() + "@example.com";
        String sifre = "TestSifresi123";

        driver.get(baseUrl + "/register");
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.kayitOl("Test Kullanıcı", email, sifre, sifre);

        wait.until(ExpectedConditions.urlContains("/login"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".success-message")));
        LoginPage loginPage = new LoginPage(driver);
        loginPage.girisYap(email, sifre);

        wait.until(ExpectedConditions.urlMatches(".*/app/?$"));
        assertTrue(driver.getCurrentUrl().contains("/app"));
    }

    @Test
    void sifrelerUyusmazsaKayitYapilamaz() {
        driver.get(baseUrl + "/register");
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.kayitOl("Test Kullanıcı", "test@example.com", "TestSifresi123", "FarkliSifre123");

        assertEquals("Şifreler birbiriyle eşleşmiyor.", registerPage.hataMesaji());
        assertTrue(driver.getCurrentUrl().contains("/register"));
    }

    @Test
    void hataliBilgilerleGirisYapilamaz() {
        driver.get(baseUrl + "/login");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.girisYap("bulunmayan-kullanici@example.com", "YanlisSifre123");

        String hata = loginPage.hataMesaji();
        assertEquals("Oturum doğrulanamadı. JWT token veya Gateway ayarlarını kontrol edin.", hata);
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    @Test
    void girisYapilmadanKorumaliSayfaAcilamaz() {
        driver.get(baseUrl + "/app/tasks");

        wait.until(ExpectedConditions.urlContains("/login"));
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    @Test
    void takimLideriWorkspaceVeGorevOlusturabilir() {
        String email = System.getenv("E2E_ADMIN_EMAIL");
        String sifre = System.getenv("E2E_ADMIN_PASSWORD");
        assertNotNull(email, "E2E_ADMIN_EMAIL tanımlanmalı; KURULUM.md dosyasına bakın.");
        assertNotNull(sifre, "E2E_ADMIN_PASSWORD tanımlanmalı; KURULUM.md dosyasına bakın.");
        assertFalse(email.isBlank(), "E2E_ADMIN_EMAIL boş olmamalı.");
        assertFalse(sifre.isBlank(), "E2E_ADMIN_PASSWORD boş olmamalı.");

        driver.get(baseUrl + "/login");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.girisYap(email, sifre);
        wait.until(ExpectedConditions.urlMatches(".*/app/?$"));

        JavascriptExecutor javascript = (JavascriptExecutor) driver;
        Object kullaniciId = javascript.executeScript(
                "return JSON.parse(window.localStorage.getItem('user')).id;");
        assertNotNull(kullaniciId);

        String workspaceAdi = "E2E Workspace " + UUID.randomUUID();
        driver.get(baseUrl + "/app/workspaces");
        WorkspacePage workspacePage = new WorkspacePage(driver);
        workspacePage.workspaceOlustur(workspaceAdi, "Selenium test alanı");
        assertTrue(workspacePage.basariMesaji().contains("Workspace oluşturuldu"));
        workspacePage.seciliWorkspaceBekle(workspaceAdi);

        String gorevAdi = "E2E Gorev " + UUID.randomUUID();
        driver.get(baseUrl + "/app/tasks");
        TasksPage tasksPage = new TasksPage(driver);
        tasksPage.gorevOlustur(gorevAdi, kullaniciId.toString(), "Selenium test görevi");

        assertEquals(gorevAdi, tasksPage.gorevBasliginiBekle(gorevAdi));
    }
}
