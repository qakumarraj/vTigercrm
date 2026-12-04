package com.expertview.vtigercrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.expertview.vtigercrm.base.BasePage;

import io.qameta.allure.Step;

public class HomePage extends BasePage {

    private final By leadsLink = By.linkText("Leads");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoggedIn() {
        waitForUrlContains("module=Home");
        return getCurrentUrl().contains("module=Home");
    }

    @Step("Click on Leads link")
    public LeadsPage clickLeadsLink() {
        click(leadsLink);
        return new LeadsPage(driver);
    }
}