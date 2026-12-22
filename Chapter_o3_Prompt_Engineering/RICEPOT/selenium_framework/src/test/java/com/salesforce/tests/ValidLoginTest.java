package com.salesforce.tests;

import com.salesforce.base.BaseTest;
import com.salesforce.config.ConfigReader;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

@Epic("Salesforce")
@Feature("Login")
public class ValidLoginTest extends BaseTest {

    @Test(priority = 1, groups = {"smoke", "ui"})
    @Story("Login page UI")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify username, Log In button and Remember me are displayed on the login page")
    public void verifyLoginPageElementsAreDisplayed() {
        SoftAssert softAssert = new SoftAssert();
        softAssert.assertTrue(loginPage.isUsernameFieldDisplayed(), "Username field is not displayed");
        softAssert.assertTrue(loginPage.isLoginButtonDisplayed(), "Log In button is not displayed");
        softAssert.assertTrue(loginPage.isRememberMeDisplayed(), "Remember me option is not displayed");
        softAssert.assertTrue(loginPage.getCurrentUrl().contains("login.salesforce.com"),
                "Current URL is not the Salesforce login URL");
        softAssert.assertAll();
    }

    @Test(priority = 2, groups = {"ui"})
    @Story("Login page UI")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify the password field is displayed and masked after submitting a username")
    public void verifyPasswordFieldIsMasked() {
        loginPage.submitUsername("qa.automation@example.com").waitForPasswordStep();
        Assert.assertTrue(loginPage.isPasswordFieldDisplayed(), "Password field is not displayed");
        Assert.assertEquals(loginPage.getPasswordFieldType(), "password", "Password field is not masked");
    }

    @Test(priority = 3, groups = {"ui"})
    @Story("Login page UI")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify the username field accepts and retains the entered value")
    public void verifyUsernameFieldAcceptsInput() {
        String username = "qa.automation@example.com";
        loginPage.enterUsername(username);
        Assert.assertEquals(loginPage.getEnteredUsername(), username, "Username field did not retain entered value");
    }

    @Test(priority = 4, groups = {"ui"})
    @Story("Remember me")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify the Remember me checkbox can be selected and deselected")
    public void verifyRememberMeToggle() {
        loginPage.setRememberMe(true);
        Assert.assertTrue(loginPage.isRememberMeSelected(), "Remember me was not selected");
        loginPage.setRememberMe(false);
        Assert.assertFalse(loginPage.isRememberMeSelected(), "Remember me was not deselected");
    }

    @Test(priority = 5, groups = {"smoke", "functional"})
    @Story("Valid login")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify a user can log in with valid credentials and Remember me selected")
    public void verifyLoginWithValidCredentials() {
        String username = ConfigReader.get("sf.username");
        String password = ConfigReader.get("sf.password");
        if (username.isEmpty() || password.isEmpty()) {
            throw new SkipException("Valid credentials not provided: set sf.username and sf.password");
        }
        loginPage.setRememberMe(true);
        loginPage.doLogin(username, password);
        Assert.assertTrue(loginPage.isLoginSuccessful(),
                "User remained on the login page after submitting valid credentials. URL: " + loginPage.getCurrentUrl());
    }
}
