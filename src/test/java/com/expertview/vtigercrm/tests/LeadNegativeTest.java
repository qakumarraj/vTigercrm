package com.expertview.vtigercrm.tests;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.expertview.vtigercrm.base.BaseTest;
import com.expertview.vtigercrm.pages.CreatLeadPage;
import com.expertview.vtigercrm.pages.HomePage;
import com.expertview.vtigercrm.pages.LoginPage;
import com.expertview.vtigercrm.utils.ConfigReader;
import com.expertview.vtigercrm.utils.ExcelUtils;

public class LeadNegativeTest extends BaseTest {

    // Excel ki "InvalidLead" sheet padhta hai. Har row = ek baar test
    @DataProvider(name = "invalidLeadData")
    public Object[][] invalidLeadData() {
        return ExcelUtils.getSheetData(ConfigReader.get("testdata.file"), "InvalidLead");
    }

    @Test(dataProvider = "invalidLeadData",
            description = "Lead must not be saved when mandatory field is empty")
    public void leadWithoutMandatoryField(Map<String, String> data) {
        // 1. Login karke Leads ka Create form kholo
        HomePage home = new LoginPage(driver).login(
                ConfigReader.get("username"), ConfigReader.get("password"));
        CreatLeadPage leadForm = home.clickLeadsLink().clickCreateLeadButton();

        // 2. Excel ka data bharo (lastName khali hai) aur Save dabao
        leadForm.createLead(data.get("firstName"), data.get("lastName"), data.get("company"));

        // 3. Alert ka text padho
        String alertText = leadForm.getValidationAlertText();
        log.info("Validation alert shown: '{}'", alertText);

        // 4. Check: alert aaya, usme "Last Name" likha hai, aur form band nahi hua
        Assert.assertFalse(alertText.isEmpty(), "No validation alert for empty mandatory field");
        Assert.assertTrue(alertText.toLowerCase().contains(data.get("expectedAlert").toLowerCase()),
                "Unexpected alert text: " + alertText);
        Assert.assertTrue(leadForm.isStillOnForm(), "Form closed, lead may have been saved");
    }
}
