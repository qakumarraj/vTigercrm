package com.expertview.vtigercrm.base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.expertview.vtigercrm.driver.DriverFactory;
import com.expertview.vtigercrm.utils.ConfigReader;

public class BaseTest {

    protected static final Logger log = LogManager.getLogger(BaseTest.class);
    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverFactory.initDriver();
        driver = DriverFactory.getDriver();
        log.info("Browser launched: {}", ConfigReader.get("browser"));
        driver.get(ConfigReader.get("url"));
        log.info("Opened URL: {}", ConfigReader.get("url"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
        log.info("Browser closed");
    }
}