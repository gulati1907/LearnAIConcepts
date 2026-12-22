package com.salesforce.driver;

import com.salesforce.config.ConfigReader;
import com.salesforce.exceptions.FrameworkException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static void initDriver() {
        String browser = ConfigReader.getRequired("browser").toLowerCase();
        boolean headless = ConfigReader.getBoolean("headless");
        WebDriver driver;
        try {
            switch (browser) {
                case "chrome" -> {
                    ChromeOptions options = new ChromeOptions();
                    options.addArguments("--disable-notifications", "--window-size=1920,1080");
                    if (headless) {
                        options.addArguments("--headless=new");
                    }
                    driver = new ChromeDriver(options);
                }
                case "firefox" -> {
                    FirefoxOptions options = new FirefoxOptions();
                    if (headless) {
                        options.addArguments("-headless");
                    }
                    driver = new FirefoxDriver(options);
                }
                case "edge" -> {
                    EdgeOptions options = new EdgeOptions();
                    options.addArguments("--disable-notifications", "--window-size=1920,1080");
                    if (headless) {
                        options.addArguments("--headless=new");
                    }
                    driver = new EdgeDriver(options);
                }
                default -> throw new FrameworkException("Unsupported browser: " + browser);
            }
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to start browser: " + browser, e);
        }
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getInt("page.load.timeout.seconds")));
        driver.manage().window().maximize();
        DRIVER.set(driver);
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new FrameworkException("WebDriver has not been initialised for the current thread");
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } catch (WebDriverException e) {
                throw new FrameworkException("Failed to quit WebDriver session", e);
            } finally {
                DRIVER.remove();
            }
        }
    }
}
