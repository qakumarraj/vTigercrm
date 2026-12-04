package com.expertview.vtigercrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.expertview.vtigercrm.base.BasePage;

import io.qameta.allure.Step;

public class CreatLeadPage extends BasePage {

    private final By firstName = By.name("firstname");
    private final By lastName = By.name("lastname");
    private final By company = By.name("company");
    private final By saveButton = By.cssSelector("input[title^='Save']");

    public CreatLeadPage(WebDriver driver) {
        super(driver);
    }

    @Step("Create lead: {1} {2}")
    public void createLead(String first, String last, String companyName) {
        type(firstName, first);
        type(lastName, last);
        type(company, companyName);
        click(saveButton);
    }

    @Step("Wait until lead is saved")
    public boolean isLeadSaved() {
        try {
            wait.until(ExpectedConditions.not(
                    ExpectedConditions.urlContains("EditView")));
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    @Step("Verify lead '{0}' is shown on detail page")
    public boolean isLeadDisplayed(String leadName) {
        try {
            wait.until(new ExpectedCondition<Boolean>() {
                @Override
                public Boolean apply(WebDriver d) {
                    return d.getPageSource().contains(leadName);
                }
            });
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            log.error("Lead '{}' not found. Current URL: {} | Title: {}",
                    leadName, driver.getCurrentUrl(), driver.getTitle());
            return false;
        }
    }
    
   @Step("Update company to: {0}")
   public void updateCompany(String newCompany) {
	   type(company, newCompany);
	   click(saveButton);
   }
   @Step("Read validation alert")
   public String getValidationAlertText() {
	   try {
		   String text=getAlertText();
		   acceptAlert();
		   return text;
	   }catch(org.openqa.selenium.TimeoutException e) {
		   return "";
	   }
   }
     public boolean isStillOnForm() {
    	 return getCurrentUrl().contains("Edit");
     }
}