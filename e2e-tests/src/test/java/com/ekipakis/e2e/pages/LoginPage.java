package com.ekipakis.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void girisYap(String email, String sifre) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email"))).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(sifre);
        driver.findElement(By.cssSelector("form.auth-card button[type='submit']")).click();
    }

    public String hataMesaji() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".error-message"))).getText();
    }
}
