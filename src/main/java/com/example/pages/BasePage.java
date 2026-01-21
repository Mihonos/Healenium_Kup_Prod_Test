package com.example.pages;


import com.epam.healenium.SelfHealingDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {
    protected SelfHealingDriver driver;
    protected WebDriverWait wait;
    protected JavascriptExecutor js;

    public BasePage(SelfHealingDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        this.js = (JavascriptExecutor) driver;
        PageFactory.initElements(driver, this);
    }

    protected WebElement findByClass(String className) {
        return driver.findElement(By.className(className)); // Healenium self-healing
    }

    /** Custom safe click: Wait + JS click for reliability */
    public void safeClick(String className) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(By.className(className)));
        js.executeScript("arguments[0].click();", element); // Bypass overlays
    }

    /** Wait for element to be visible */
    public void waitForVisible(String className) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className(className)));
    }

    /** Scroll to element (for lazy-load) */
    public void scrollToElement(String className) {
        WebElement element = findByClass(className);
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        waitForVisible(className); // Ensure loaded
    }
}

