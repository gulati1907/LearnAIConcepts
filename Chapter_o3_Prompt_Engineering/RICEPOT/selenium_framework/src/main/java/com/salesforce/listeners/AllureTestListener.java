package com.salesforce.listeners;

import com.salesforce.driver.DriverFactory;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

public class AllureTestListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        attachEvidence(result);
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        attachEvidence(result);
    }

    private void attachEvidence(ITestResult result) {
        if (!DriverFactory.hasDriver()) {
            return;
        }
        try {
            byte[] screenshot = ((TakesScreenshot) DriverFactory.getDriver()).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(result.getName() + " - Screenshot", "image/png", new ByteArrayInputStream(screenshot), "png");
            String url = DriverFactory.getDriver().getCurrentUrl();
            Allure.addAttachment(result.getName() + " - URL", "text/plain",
                    new ByteArrayInputStream(String.valueOf(url).getBytes(StandardCharsets.UTF_8)), "txt");
        } catch (WebDriverException e) {
            Allure.addAttachment(result.getName() + " - Evidence Error", "text/plain",
                    new ByteArrayInputStream(String.valueOf(e.getMessage()).getBytes(StandardCharsets.UTF_8)), "txt");
        }
    }
}
