package com.orangehrm.pages;

import com.orangehrm.actiondriver.ActionDriver;
import com.orangehrm.utilities.LoggerManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;

public class LoginPage {
    private ActionDriver actionDriver;

    private By userNameField = By.name("username");
    private By passwordField = By.cssSelector("input[type='password']");
    private By loginBtn = By.xpath("//button[text()=' Login ']");
    private By errorMessage = By.xpath("//p[text()='Invalid credentials']");
    private By loginPageTitle = By.xpath("//h5[text()='Login']");

    public static final Logger logger = LoggerManager.getLogger(LoginPage.class);

    public LoginPage(ActionDriver actionDriver){
        this.actionDriver = actionDriver;
        logger.info("LoginPage ActionDriver: " + actionDriver);
    }

    public void login(String userName, String password){
        actionDriver.enterText(userNameField, userName);
        actionDriver.enterText(passwordField, password);
        actionDriver.click(loginBtn);
    }

    public boolean isErrorMessageDisplayed(){
        return actionDriver.isDisplayed(errorMessage);
    }

    public String getErrorMessageText(){
        return actionDriver.getText(errorMessage);
    }

    public boolean verifyErrorMessage(String expectedErrorMessage){
        return actionDriver.compareText(errorMessage, expectedErrorMessage);
    }

    public boolean verifyLoginPageTitle(String expectedTitle){
        return actionDriver.compareText(loginPageTitle, expectedTitle);
    }
}
