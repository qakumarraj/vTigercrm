package com.expertview.vtigercrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.expertview.vtigercrm.base.BasePage;

import io.qameta.allure.Step;

public class LeadsPage extends BasePage {

    private final By createLeadButton = By.cssSelector("img[title='Create Lead...']");

    public LeadsPage(WebDriver driver) {
        super(driver);
    }

    @Step("Click on Create Lead button")
    public CreatLeadPage clickCreateLeadButton() {
        click(createLeadButton);
        return new CreatLeadPage(driver);
    }
}