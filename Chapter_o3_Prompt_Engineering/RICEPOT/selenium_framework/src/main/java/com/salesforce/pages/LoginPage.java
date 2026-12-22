package com.salesforce.pages;

import com.salesforce.config.ConfigReader;
import com.salesforce.exceptions.FrameworkException;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    @FindBy(xpath = "//input[@id='username']")
    private WebElement usernameInput;

    @FindBy(xpath = "//input[@id='password']")
    private WebElement passwordInput;

    @FindBy(xpath = "//input[@id='Login']")
    private WebElement loginButton;

    @FindBy(xpath = "//input[@id='rememberUn']")
    private WebElement rememberMeCheckbox;

    @FindBy(xpath = "//label[@for='rememberUn']")
    private WebElement rememberMeLabel;

    @FindBy(xpath = "//div[@id='error']")
    private WebElement errorMessage;

    public LoginPage(WebDriver driver) {
        if (driver == null) {
            throw new FrameworkException("WebDriver instance passed to LoginPage is null");
        }
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds")));
        PageFactory.initElements(driver, this);
    }

    @Step("Open Salesforce login page: {url}")
    public LoginPage open(String url) {
        try {
            driver.get(url);
            wait.until(ExpectedConditions.visibilityOf(usernameInput));
            return this;
        } catch (TimeoutException e) {
            throw new FrameworkException("Salesforce login page did not load within timeout: " + url, e);
        } catch (WebDriverException e) {
            throw new FrameworkException("Unable to navigate to Salesforce login page: " + url, e);
        }
    }

    @Step("Enter username: {username}")
    public LoginPage enterUsername(String username) {
        type(usernameInput, username, "Username");
        return this;
    }

    @Step("Enter password")
    public LoginPage enterPassword(String password) {
        type(passwordInput, password, "Password");
        return this;
    }

    @Step("Click Log In button")
    public void clickLogin() {
        click(loginButton, "Log In button");
    }

    @Step("Submit username: {username}")
    public LoginPage submitUsername(String username) {
        enterUsername(username);
        clickLogin();
        return this;
    }

    @Step("Wait for password step")
    public LoginPage waitForPasswordStep() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@id='password']")));
            return this;
        } catch (TimeoutException e) {
            throw new FrameworkException("Password field was not displayed after submitting username", e);
        }
    }

    @Step("Submit password")
    public void submitPassword(String password) {
        waitForPasswordStep();
        enterPassword(password);
        clickLogin();
    }

    @Step("Login with username: {username}")
    public void doLogin(String username, String password) {
        submitUsername(username);
        submitPassword(password);
    }

    @Step("Set Remember me checkbox to: {shouldBeSelected}")
    public LoginPage setRememberMe(boolean shouldBeSelected) {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//input[@id='rememberUn']")));
            if (rememberMeCheckbox.isSelected() != shouldBeSelected) {
                try {
                    wait.until(ExpectedConditions.elementToBeClickable(rememberMeCheckbox)).click();
                } catch (ElementClickInterceptedException | TimeoutException e) {
                    wait.until(ExpectedConditions.elementToBeClickable(rememberMeLabel)).click();
                }
            }
            wait.until(ExpectedConditions.elementSelectionStateToBe(rememberMeCheckbox, shouldBeSelected));
            return this;
        } catch (TimeoutException | NoSuchElementException | StaleElementReferenceException e) {
            throw new FrameworkException("Unable to set Remember me checkbox to: " + shouldBeSelected, e);
        }
    }

    public boolean isRememberMeSelected() {
        try {
            return rememberMeCheckbox.isSelected();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            throw new FrameworkException("Remember me checkbox is not available", e);
        }
    }

    public boolean isUsernameFieldDisplayed() {
        return isDisplayed(usernameInput);
    }

    public boolean isPasswordFieldDisplayed() {
        return isDisplayed(passwordInput);
    }

    public boolean isLoginButtonDisplayed() {
        return isDisplayed(loginButton);
    }

    public boolean isRememberMeDisplayed() {
        return isDisplayed(rememberMeLabel);
    }

    public String getPasswordFieldType() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(passwordInput)).getDomAttribute("type");
        } catch (TimeoutException | NoSuchElementException e) {
            throw new FrameworkException("Password field is not visible", e);
        }
    }

    public String getEnteredUsername() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(usernameInput)).getDomProperty("value");
        } catch (TimeoutException | NoSuchElementException e) {
            throw new FrameworkException("Username field is not visible", e);
        }
    }

    @Step("Read login error message")
    public String getErrorMessage() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(errorMessage)).getText().trim();
        } catch (TimeoutException e) {
            throw new FrameworkException("Login error message was not displayed within timeout", e);
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            throw new FrameworkException("Login error message element is not available", e);
        }
    }

    public boolean isErrorMessageDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(errorMessage));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    @Step("Wait for navigation away from login page")
    public boolean isLoginSuccessful() {
        try {
            return wait.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.xpath("//input[@id='password']")));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    private void type(WebElement element, String value, String fieldName) {
        try {
            WebElement field = wait.until(ExpectedConditions.visibilityOf(element));
            field.clear();
            if (value != null && !value.isEmpty()) {
                field.sendKeys(value);
            }
        } catch (TimeoutException e) {
            throw new FrameworkException(fieldName + " field was not visible within timeout", e);
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            throw new FrameworkException(fieldName + " field is not available for input", e);
        }
    }

    private void click(WebElement element, String elementName) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element)).click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        } catch (TimeoutException e) {
            throw new FrameworkException(elementName + " was not clickable within timeout", e);
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            throw new FrameworkException(elementName + " is not available to click", e);
        }
    }

    private boolean isDisplayed(WebElement element) {
        try {
            return wait.until(ExpectedConditions.visibilityOf(element)).isDisplayed();
        } catch (TimeoutException | NoSuchElementException e) {
            return false;
        }
    }
}
