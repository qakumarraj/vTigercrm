package com.expertview.vtigercrm.listeners;

import java.io.ByteArrayInputStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.expertview.vtigercrm.driver.DriverFactory;
import com.expertview.vtigercrm.reports.ExtentManager;
import com.expertview.vtigercrm.reports.ExtentTestManager;

import io.qameta.allure.Allure;

public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);
    private static final ExtentReports extent = ExtentManager.getInstance();

    @Override
    public void onTestStart(ITestResult result) {
        log.info("========== START: {} ==========", result.getName());

        String name = result.getName();
        if (result.getParameters().length > 0) {
            name = name + " " + result.getParameters()[0];
        }
        String desc = result.getMethod().getDescription();
        ExtentTest test = extent.createTest(name, desc == null ? "" : desc);
        test.assignCategory(result.getTestClass().getRealClass().getSimpleName());
        ExtentTestManager.setTest(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("========== PASSED: {} ==========", result.getName());
        ExtentTestManager.getTest().pass("Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.error("========== FAILED: {} ==========", result.getName());
        log.error("Reason: {}", result.getThrowable().getMessage());

        ExtentTest test = ExtentTestManager.getTest();
        test.fail(result.getThrowable());

        WebDriver driver = DriverFactory.getDriver();
        if (driver != null) {
            TakesScreenshot shot = (TakesScreenshot) driver;
            byte[] bytes = shot.getScreenshotAs(OutputType.BYTES);
            String base64 = shot.getScreenshotAs(OutputType.BASE64);

            Allure.addAttachment("Failure Screenshot", "image/png",
                    new ByteArrayInputStream(bytes), "png");
            test.fail("Failure screenshot",
                    MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
            log.info("Failure screenshot attached to Allure and Extent report");
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("========== SKIPPED: {} ==========", result.getName());
        ExtentTest test = ExtentTestManager.getTest();
        if (result.getThrowable() != null) {
            test.skip(result.getThrowable());
        } else {
            test.skip("Test skipped or retried");
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        extent.flush();
        log.info("Extent report written");
    }
}