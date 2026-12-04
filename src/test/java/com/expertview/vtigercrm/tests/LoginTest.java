package com.expertview.vtigercrm.tests;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.expertview.vtigercrm.base.BaseTest;
import com.expertview.vtigercrm.pages.HomePage;
import com.expertview.vtigercrm.pages.LoginPage;
import com.expertview.vtigercrm.utils.ConfigReader;
import com.expertview.vtigercrm.utils.ExcelUtils;

public class LoginTest extends BaseTest {

    @DataProvider(name = "invalidLoginData")
    public Object[][] invalidLoginData() {
        return ExcelUtils.getSheetData(ConfigReader.get("testdata.file"), "InvalidLogin");
    }

    @Test(description = "Valid login to Vtiger")
    public void validLogin() {
        HomePage home = new LoginPage(driver).login(
                ConfigReader.get("username"), ConfigReader.get("password"));

        Assert.assertTrue(home.isLoggedIn(), "Login failed, home page not loaded");
    }

    @Test(dataProvider = "invalidLoginData", description = "Login must fail with wrong credentials")
    public void invalidLogin(Map<String, String> data) {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginWithInvalidCredentials(data.get("username"), data.get("password"));

        Assert.assertTrue(loginPage.isLoginRejected(),
                "User got logged in with wrong credentials");
    }
}