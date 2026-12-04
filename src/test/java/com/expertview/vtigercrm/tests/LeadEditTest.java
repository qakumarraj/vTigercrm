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

public class LeadEditTest extends BaseTest {

    private String lastName;                 // cleanup ko batata hai kaunsi lead delete karni hai
    private boolean leadCreated = false;     // lead bani hi nahi to delete nahi karna

    @DataProvider(name = "editLeadData")
    public Object[][] editLeadData() {
        return ExcelUtils.getSheetData(ConfigReader.get("testdata.file"), "EditLead");
    }

    @Test(dataProvider = "editLeadData",
            description = "Edit an existing lead and verify the updated company")
    public void editLead(Map<String, String> data) {
        // 1. Login, phir Create Lead form
        HomePage home = new LoginPage(driver).login(
                ConfigReader.get("username"), ConfigReader.get("password"));
        CreatLeadPage leadForm = home.clickLeadsLink().clickCreateLeadButton();

        // 2. Lead banao (naam me time jodte hain taaki har baar unique ho)
        lastName = data.get("lastName") + System.currentTimeMillis();
        leadForm.createLead(data.get("firstName"), lastName, data.get("company"));
        leadCreated = true;
        Assert.assertTrue(leadForm.isLeadSaved(), "Lead was not saved");
        Assert.assertTrue(leadForm.isLeadDisplayed(lastName), "Lead not shown: " + lastName);

        // 3. Detail page se Edit dabao, company badlo
        CreatLeadPage editForm = new LeadDetailPage(driver).clickEditButton();
        editForm.updateCompany(data.get("newCompany"));

        // 4. Check: naya company naam detail page par dikh raha hai
        Assert.assertTrue(editForm.isLeadSaved(), "Edited lead was not saved");
        Assert.assertTrue(editForm.isLeadDisplayed(data.get("newCompany")),
                "Updated company not shown: " + data.get("newCompany"));
    }

    // Har test ke baad chalta hai: banayi hui lead delete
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
