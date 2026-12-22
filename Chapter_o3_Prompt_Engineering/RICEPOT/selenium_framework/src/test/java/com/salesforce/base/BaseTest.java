package com.salesforce.base;

import com.salesforce.config.ConfigReader;
import com.salesforce.driver.DriverFactory;
import com.salesforce.exceptions.FrameworkException;
import com.salesforce.pages.LoginPage;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;

public abstract class BaseTest {

    protected String baseUrl;
    protected LoginPage loginPage;

    @BeforeTest(alwaysRun = true)
    public void loadConfiguration() {
        baseUrl = ConfigReader.getRequired("base.url");
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        try {
            DriverFactory.initDriver();
            loginPage = new LoginPage(DriverFactory.getDriver()).open(baseUrl);
        } catch (FrameworkException e) {
            DriverFactory.quitDriver();
            throw e;
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    @AfterTest(alwaysRun = true)
    public void cleanUp() {
        if (DriverFactory.hasDriver()) {
            DriverFactory.quitDriver();
        }
    }
}
