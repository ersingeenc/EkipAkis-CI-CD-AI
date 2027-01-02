package com.ekipakis.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class WorkspacePage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By olusturButonu = By.xpath("//button[normalize-space()='Workspace oluştur']");
    private final By form = By.xpath("//form[.//button[normalize-space()='Oluştur']]");

    public WorkspacePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void workspaceOlustur(String ad, String aciklama) {
        wait.until(ExpectedConditions.elementToBeClickable(olusturButonu)).click();
        WebElement workspaceForm = wait.until(ExpectedConditions.visibilityOfElementLocated(form));
        workspaceForm.findElement(By.tagName("input")).sendKeys(ad);
        workspaceForm.findElement(By.tagName("textarea")).sendKeys(aciklama);
        workspaceForm.findElement(By.xpath(".//button[normalize-space()='Oluştur']")).click();
    }

    public void seciliWorkspaceBekle(String ad) {
        wait.until(driver -> {
            WebElement select = driver.findElement(By.cssSelector(".workspace-switcher select"));
            return new Select(select).getFirstSelectedOption().getText().equals(ad);
        });
    }

    public String basariMesaji() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".alert-success"))).getText();
    }
}
