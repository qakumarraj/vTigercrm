package com.expertview.vtigercrm.base;

import io.qameta.allure.Attachment;
import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.expertview.vtigercrm.utils.ConfigReader;

import java.time.Duration;
import java.util.List;
import java.util.Set;

/**
 * Generic, reusable methods only. Site-specific logic goes in page classes.
 * Rule: normal actions -> fail with clear message (rethrow).
 *       boolean/optional methods -> swallow exception and return false.
 */
public class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final Logger log = LogManager.getLogger(this.getClass());

    private final int timeoutSec = ConfigReader.getInt("timeout");

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSec));
    }

    // ---------------------------------------------------------------
    // WAITS
    // ---------------------------------------------------------------
    protected WebElement waitForVisible(By locator) {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            log.error("Element not visible: {}", locator);
            throw new RuntimeException("Element not visible within " + timeoutSec + "s: " + locator, e);
        }
    }

    protected WebElement waitForClickable(By locator) {
        try {
            return wait.until(ExpectedConditions.elementToBeClickable(locator));
        } catch (TimeoutException e) {
            log.error("Element not clickable: {}", locator);
            throw new RuntimeException("Element not clickable within " + timeoutSec + "s: " + locator, e);
        }
    }

    protected boolean waitForInvisible(By locator) {
        try {
            return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            log.error("Element still visible: {}", locator);
            throw new RuntimeException("Element still visible after " + timeoutSec + "s: " + locator, e);
        }
    }

    protected void waitForUrlContains(String text) {
        try {
            wait.until(ExpectedConditions.urlContains(text));
        } catch (TimeoutException e) {
            log.error("URL does not contain '{}', current: {}", text, driver.getCurrentUrl());
            throw new RuntimeException("URL does not contain: " + text, e);
        }
    }

    protected void waitForTitle(String title) {
        try {
            wait.until(ExpectedConditions.titleIs(title));
        } catch (TimeoutException e) {
            log.error("Title is not '{}', current: {}", title, driver.getTitle());
            throw new RuntimeException("Title mismatch. Expected: " + title, e);
        }
    }

    // ---------------------------------------------------------------
    // ELEMENT ACTIONS
    // ---------------------------------------------------------------
    @Step("Click on: {0}")
    protected void click(By locator) {
        try {
            waitForClickable(locator).click();
            log.info("Clicked on: {}", locator);
        } catch (StaleElementReferenceException e) {
            // DOM refreshed, retry once
            log.warn("Stale element, retrying click: {}", locator);
            waitForClickable(locator).click();
        }
    }

    @Step("Type '{1}' in: {0}")
    protected void type(By locator, String text) {
        WebElement el = waitForVisible(locator);
        el.clear();
        el.sendKeys(text);
        log.info("Typed '{}' in: {}", text, locator);
    }
    @Step("Type secret value in: {0}")
    protected void typeSecret(By locator, String text) {
        WebElement el = waitForVisible(locator);
        el.clear();
        el.sendKeys(text);
        log.info("Typed secret value in: {}", locator);
    }

    @Step("Get text from: {0}")
    protected String getText(By locator) {
        String text = waitForVisible(locator).getText();
        log.info("Text from {}: {}", locator, text);
        return text;
    }

    protected String getAttribute(By locator, String attribute) {
        return waitForVisible(locator).getDomAttribute(attribute);
    }

    // Boolean methods: swallow exception, return false
    protected boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    protected boolean isEnabled(By locator) {
        try {
            return driver.findElement(locator).isEnabled();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    protected List<WebElement> getElements(By locator) {
        return driver.findElements(locator);
    }

    // ---------------------------------------------------------------
    // DROPDOWN
    // ---------------------------------------------------------------
    @Step("Select '{1}' by text in: {0}")
    protected void selectByVisibleText(By locator, String text) {
        new Select(waitForVisible(locator)).selectByVisibleText(text);
        log.info("Selected '{}' in: {}", text, locator);
    }

    @Step("Select '{1}' by value in: {0}")
    protected void selectByValue(By locator, String value) {
        new Select(waitForVisible(locator)).selectByValue(value);
        log.info("Selected value '{}' in: {}", value, locator);
    }

    protected void selectByIndex(By locator, int index) {
        new Select(waitForVisible(locator)).selectByIndex(index);
        log.info("Selected index {} in: {}", index, locator);
    }

    // ---------------------------------------------------------------
    // MOUSE / JAVASCRIPT
    // ---------------------------------------------------------------
    @Step("Hover on: {0}")
    protected void hover(By locator) {
        new Actions(driver).moveToElement(waitForVisible(locator)).perform();
    }

    protected void rightClick(By locator) {
        new Actions(driver).contextClick(waitForVisible(locator)).perform();
    }

    protected void doubleClick(By locator) {
        new Actions(driver).doubleClick(waitForVisible(locator)).perform();
    }

    protected void dragAndDrop(By source, By target) {
        new Actions(driver).dragAndDrop(waitForVisible(source), waitForVisible(target)).perform();
    }

    protected void scrollToElement(By locator) {
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", waitForVisible(locator));
    }

    @Step("JS click on: {0}")
    protected void jsClick(By locator) {
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].click();", waitForVisible(locator));
        log.info("JS clicked on: {}", locator);
    }

    // ---------------------------------------------------------------
    // FRAME / WINDOW / ALERT
    // ---------------------------------------------------------------
    protected void switchToFrame(By locator) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(locator));
    }

    protected void switchToDefault() {
        driver.switchTo().defaultContent();
    }

    protected void switchToWindow(String title) {
        Set<String> handles = driver.getWindowHandles();
        for (String handle : handles) {
            driver.switchTo().window(handle);
            if (driver.getTitle().equals(title)) {
                log.info("Switched to window: {}", title);
                return;
            }
        }
        throw new RuntimeException("Window not found with title: " + title);
    }

    protected void acceptAlert() {
        wait.until(ExpectedConditions.alertIsPresent()).accept();
    }

    protected void dismissAlert() {
        wait.until(ExpectedConditions.alertIsPresent()).dismiss();
    }

    protected String getAlertText() {
        return wait.until(ExpectedConditions.alertIsPresent()).getText();
    }

    // ---------------------------------------------------------------
    // UTILITY
    // ---------------------------------------------------------------
    protected String getTitle() {
        return driver.getTitle();
    }

    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    @Step("Upload file: {1}")
    protected void uploadFile(By locator, String absolutePath) {
        // file input must be <input type="file">, no click needed
        driver.findElement(locator).sendKeys(absolutePath);
        log.info("Uploaded file: {}", absolutePath);
    }

    @Attachment(value = "Screenshot", type = "image/png")
    public byte[] takeScreenshot() {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }
}