package com.salesforce.tests;

import com.salesforce.base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Epic("Salesforce")
@Feature("Login")
public class InvalidLoginTest extends BaseTest {

    private static final String INVALID_CREDENTIALS_MESSAGE = "Please check your username and password";
    private static final String EMPTY_PASSWORD_MESSAGE = "Please enter your password";
    private static final String EMPTY_USERNAME_MESSAGE = "Please enter your username";

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][]{
                {"invalid.user@example.com", "WrongPass@123", INVALID_CREDENTIALS_MESSAGE},
                {"invalid.user@example.com", "' OR '1'='1", INVALID_CREDENTIALS_MESSAGE}
        };
    }

    @Test(priority = 5, groups = {"regression", "negative"})
    @Story("Invalid login")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify a malformed username containing script markup does not proceed to the password step")
    public void verifyMalformedUsernameDoesNotProceedToPasswordStep() {
        loginPage.submitUsername("<script>alert(1)</script>");
        Assert.assertFalse(loginPage.isPasswordFieldDisplayed(), "Password step was displayed for a malformed username");
        Assert.assertTrue(loginPage.isUsernameFieldDisplayed(), "User was navigated away from the login page");
    }

    @Test(priority = 1, dataProvider = "invalidCredentials", groups = {"regression", "negative"})
    @Story("Invalid login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify login is rejected and an error is displayed for invalid credentials")
    public void verifyLoginFailsWithInvalidCredentials(String username, String password, String expectedMessage) {
        loginPage.doLogin(username, password);
        String actualMessage = loginPage.getErrorMessage();
        Assert.assertTrue(actualMessage.contains(expectedMessage),
                "Unexpected error message. Expected to contain: [" + expectedMessage + "] Actual: [" + actualMessage + "]");
        Assert.assertTrue(loginPage.isUsernameFieldDisplayed(), "User was navigated away from the login page");
    }

    @Test(priority = 2, groups = {"regression", "negative"})
    @Story("Invalid login")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify login is rejected when the password is empty")
    public void verifyLoginFailsWithEmptyPassword() {
        loginPage.doLogin("invalid.user@example.com", "");
        String actualMessage = loginPage.getErrorMessage();
        Assert.assertTrue(actualMessage.contains(EMPTY_PASSWORD_MESSAGE),
                "Unexpected error message. Expected to contain: [" + EMPTY_PASSWORD_MESSAGE + "] Actual: [" + actualMessage + "]");
    }

    @Test(priority = 3, groups = {"regression", "negative"})
    @Story("Invalid login")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify login is rejected when the username is empty")
    public void verifyLoginFailsWithEmptyUsername() {
        loginPage.submitUsername("");
        String actualMessage = loginPage.getErrorMessage();
        Assert.assertTrue(actualMessage.contains(EMPTY_USERNAME_MESSAGE),
                "Unexpected error message. Expected to contain: [" + EMPTY_USERNAME_MESSAGE + "] Actual: [" + actualMessage + "]");
        Assert.assertTrue(loginPage.isUsernameFieldDisplayed(), "User was navigated away from the login page");
    }

    @Test(priority = 4, groups = {"regression", "negative"})
    @Story("Invalid login")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify password field remains displayed and masked after a failed login attempt")
    public void verifyPasswordFieldRemainsMaskedAfterFailedLogin() {
        loginPage.doLogin("invalid.user@example.com", "WrongPass@123");
        loginPage.getErrorMessage();
        Assert.assertTrue(loginPage.isPasswordFieldDisplayed(), "Password field is not displayed after failed login");
        Assert.assertEquals(loginPage.getPasswordFieldType(), "password", "Password field is not masked after failed login");
    }
}
