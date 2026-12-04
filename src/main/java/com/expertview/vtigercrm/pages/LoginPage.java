package com.expertview.vtigercrm.pages;



import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.expertview.vtigercrm.base.BasePage;

import io.qameta.allure.Step;

public class LoginPage extends BasePage {

    private final By username = By.name("user_name");
    private final By password = By.name("user_password");
    private final By signInButton =By.id("submitButton");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Login as user: {0}")
    public HomePage login(String user, String pass) {
        typeSecret(username, user);
        typeSecret(password, pass);
        click(signInButton);
        return new HomePage(driver);
    }
    @Step("Login with wrong credentials: {0}")
    public void loginWithInvalidCredentials(String user, String pass) {
        typeSecret(username, user);
        typeSecret(password, pass);
        click(signInButton);
    }

    public boolean isLoginRejected() {
        try {
            wait.until(ExpectedConditions.urlContains("module=Home"));
            return false;
        } catch (TimeoutException e) {
            return isDisplayed(username);
        }
    }
}