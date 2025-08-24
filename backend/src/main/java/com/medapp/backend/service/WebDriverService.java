package com.medapp.backend.service;

import com.medapp.backend.config.SeleniumConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebDriverService {

    private final SeleniumConfig seleniumConfig;

    public Document loadPageWithJavaScript(String url, String waitForSelector, int timeoutSeconds) {
        WebDriver driver = null;
        try {
            log.debug("Loading URL with JavaScript: {}", url);

            // Create a new WebDriver instance
            driver = seleniumConfig.createWebDriver();

            // Navigate to the URL
            driver.get(url);

            // Wait for page to load
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));

            // Wait for specific element if provided
            if (waitForSelector != null && !waitForSelector.trim().isEmpty()) {
                try {
                    wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(waitForSelector)));
                    log.debug("Found element with selector: {}", waitForSelector);
                } catch (Exception e) {
                    log.warn("Timeout waiting for selector '{}': {}", waitForSelector, e.getMessage());
                }
            }

            // Wait for page to be ready
            wait.until(webDriver -> ((JavascriptExecutor) webDriver)
                    .executeScript("return document.readyState").equals("complete"));

//            Thread.sleep(2000);

            String pageSource = driver.getPageSource();

            // Parse with Jsoup
            Document doc = Jsoup.parse(pageSource, url);
            log.debug("Successfully loaded page with JavaScript for URL: {}", url);

            return doc;

        } catch (Exception e) {
            log.error("Error loading page with JavaScript for URL {}: {}", url, e.getMessage(), e);
            throw new RuntimeException("Failed to load page with JavaScript: " + e.getMessage(), e);
        } finally {
            // Always close the driver
            if (driver != null) {
                try {
                    driver.quit();
                    log.debug("WebDriver closed successfully");
                } catch (Exception e) {
                    log.warn("Error closing WebDriver: {}", e.getMessage());
                }
            }
        }
    }

    public Document loadPageUntilTextAppears(String url, String expectedText, int timeoutSeconds) {
        WebDriver driver = null;
        try {
            log.debug("Loading URL and waiting for text '{}': {}", expectedText, url);

            // Create a new WebDriver instance
            driver = seleniumConfig.createWebDriver();

            // Navigate to the URL
            driver.get(url);

            // Wait for page to load
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));

            // Wait for specific text to appear
            try {
                wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), expectedText));
                log.debug("Found expected text: {}", expectedText);
            } catch (Exception e) {
                log.warn("Timeout waiting for text '{}': {}", expectedText, e.getMessage());
            }

            // Wait for page to be ready
            wait.until(webDriver -> ((JavascriptExecutor) webDriver)
                    .executeScript("return document.readyState").equals("complete"));

            // Additional wait for dynamic content
            // Thread.sleep(2000);

            // Get the page source after JavaScript execution
            String pageSource = driver.getPageSource();

            // Parse with Jsoup
            Document doc = Jsoup.parse(pageSource, url);
            log.debug("Successfully loaded page with JavaScript for URL: {}", url);

            return doc;

        } catch (Exception e) {
            log.error("Error loading page with JavaScript for URL {}: {}", url, e.getMessage(), e);
            throw new RuntimeException("Failed to load page with JavaScript: " + e.getMessage(), e);
        } finally {
            // Always close the driver
            if (driver != null) {
                try {
                    driver.quit();
                    log.debug("WebDriver closed successfully");
                } catch (Exception e) {
                    log.warn("Error closing WebDriver: {}", e.getMessage());
                }
            }
        }
    }

}
