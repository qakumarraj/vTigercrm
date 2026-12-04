package com.expertview.vtigercrm.tests;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.expertview.vtigercrm.base.BaseTest;
import com.expertview.vtigercrm.pages.CreatLeadPage;
import com.expertview.vtigercrm.pages.HomePage;
import com.expertview.vtigercrm.pages.LeadDetailPage;
import com.expertview.vtigercrm.pages.LoginPage;
import com.expertview.vtigercrm.utils.ConfigReader;
import com.expertview.vtigercrm.utils.ExcelUtils;

public class LeadTest extends BaseTest {

    private String lastName;
    private boolean leadCreated = false;

    @DataProvider(name = "leadData")
    public Object[][] leadData() {
        return ExcelUtils.getSheetData(ConfigReader.get("testdata.file"), "Leads");
    }

    @Test(dataProvider = "leadData", description = "Create a new lead from Excel data")
    public void createLead(Map<String, String> data) {
        HomePage home = new LoginPage(driver).login(
                ConfigReader.get("username"), ConfigReader.get("password"));

        CreatLeadPage leadForm = home.clickLeadsLink().clickCreateLeadButton();

        lastName = data.get("lastName") + System.currentTimeMillis();
        leadForm.createLead(data.get("firstName"), lastName, data.get("company"));
        leadCreated = true;

        Assert.assertTrue(leadForm.isLeadSaved(), "Lead was not saved");
        Assert.assertTrue(leadForm.isLeadDisplayed(lastName),
                "Lead name not found on detail page: " + lastName);
    }

    @AfterMethod(alwaysRun = true)
    public void deleteCreatedLead() {
        if (!leadCreated) {
            return;
        }
        try {
            new LeadDetailPage(driver).deleteLead(lastName);
        } catch (Exception e) {
            log.warn("Cleanup failed, delete lead '{}' manually. Reason: {}",
                    lastName, e.getMessage());
        } finally {
            leadCreated = false;
        }
    }
}