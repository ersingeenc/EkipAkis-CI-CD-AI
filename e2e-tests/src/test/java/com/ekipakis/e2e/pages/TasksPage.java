package com.ekipakis.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class TasksPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public TasksPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void gorevOlustur(String baslik, String kullaniciId, String aciklama) {
        By yeniGorev = By.xpath("//button[normalize-space()='Yeni görev']");
        wait.until(ExpectedConditions.elementToBeClickable(yeniGorev)).click();

        By formAlani = By.cssSelector("form.task-create-form");
        WebElement form = wait.until(ExpectedConditions.visibilityOfElementLocated(formAlani));
        form.findElement(By.xpath(".//label[.//span[normalize-space()='Görev başlığı']]//input"))
                .sendKeys(baslik);
        form.findElement(By.xpath(".//label[.//span[normalize-space()='Kullanıcı ID']]//input"))
                .sendKeys(kullaniciId);
        form.findElement(By.tagName("textarea")).sendKeys(aciklama);
        form.findElement(By.xpath(".//button[normalize-space()='Görevi oluştur']")).click();
    }

    public String gorevBasliginiBekle(String baslik) {
        By kartlar = By.xpath("//article[contains(@class,'kanban-task')]//h3[normalize-space()='" + baslik + "']");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(kartlar)).getText();
    }
}
