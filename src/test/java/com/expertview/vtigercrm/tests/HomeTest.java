package com.expertview.vtigercrm.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.expertview.vtigercrm.base.BaseTest;
import com.expertview.vtigercrm.pages.HomePage;
import com.expertview.vtigercrm.pages.LoginPage;
import com.expertview.vtigercrm.utils.ConfigReader;

public class HomeTest extends BaseTest {

    @Test(description = "Home page opens after login")
    public void verifyHomePageAfterLogin() {
        HomePage home = new LoginPage(driver).login(
                ConfigReader.get("username"), ConfigReader.get("password"));

        Assert.assertTrue(home.isLoggedIn(), "Home page not loaded");
    }
}