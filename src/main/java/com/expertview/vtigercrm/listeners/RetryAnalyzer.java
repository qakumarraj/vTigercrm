package com.expertview.vtigercrm.listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import com.expertview.vtigercrm.utils.ConfigReader;

public class RetryAnalyzer implements IRetryAnalyzer {

    private int count = 0;
    private final int maxRetry = ConfigReader.getInt("retry");

    @Override
    public boolean retry(ITestResult result) {
        if (count < maxRetry) {
            count++;
            org.apache.logging.log4j.LogManager.getLogger(RetryAnalyzer.class)
            .warn("Retrying {} (attempt {} of {})", result.getName(), count, maxRetry);
            return true;
        }
        return false;
    }
}