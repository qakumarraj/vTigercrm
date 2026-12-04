package com.expertview.vtigercrm.pages;

import java.security.PublicKey;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.expertview.vtigercrm.base.BasePage;

import io.qameta.allure.Step;

public class LeadDetailPage extends BasePage {

    private final By deleteButton =
            By.cssSelector("input[name='Delete'], input[value='Delete']");
    private final By editButton=By.cssSelector("input[name='Edit']");

    public LeadDetailPage(WebDriver driver) {
        super(driver);
    }

    @Step("Delete lead '{0}'")
    public void deleteLead(String leadName) {
        // Safety: delete only if we are on this lead's own page
        if (!driver.getPageSource().contains(leadName)) {
            throw new IllegalStateException(
                    "Not on detail page of lead " + leadName + ", delete skipped");
        }
        click(deleteButton);
        acceptAlert();
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("DetailView")));
        log.info("Lead deleted: {}", leadName);
    }
    @Step("Click Edit Button ")
    public CreatLeadPage clickEditButton() {
		click(editButton);
		return new CreatLeadPage(driver);
	}
}