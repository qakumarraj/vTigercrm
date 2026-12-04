package com.expertview.vtigercrm.reports;

import java.text.SimpleDateFormat;
import java.util.Date;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.expertview.vtigercrm.utils.ConfigReader;

public class ExtentManager {

    private static ExtentReports extent;

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            String time = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String path = System.getProperty("user.dir")
                    + "/reports/ExtentReport_" + time + ".html";

            ExtentSparkReporter spark = new ExtentSparkReporter(path);
            spark.config().setReportName(ConfigReader.get("report.name"));
            spark.config().setDocumentTitle(ConfigReader.get("report.title"));
            spark.config().setTheme(Theme.STANDARD);

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Company", ConfigReader.get("report.company"));
            extent.setSystemInfo("Browser", ConfigReader.get("browser"));
            extent.setSystemInfo("URL", ConfigReader.get("url"));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java", System.getProperty("java.version"));
        }
        return extent;
    }
}