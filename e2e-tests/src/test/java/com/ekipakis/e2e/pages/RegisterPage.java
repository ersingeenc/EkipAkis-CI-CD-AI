package com.ekipakis.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class RegisterPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public RegisterPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void kayitOl(String ad, String email, String sifre, String sifreTekrar) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("name"))).sendKeys(ad);
        driver.findElement(By.id("email")).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(sifre);
        driver.findElement(By.id("confirmPassword")).sendKeys(sifreTekrar);
        driver.findElement(By.cssSelector("form.auth-card button[type='submit']")).click();
    }

    public String hataMesaji() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".error-message"))).getText();
    }
}
