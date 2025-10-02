package com.orangehrm.pages;

import com.orangehrm.actiondriver.ActionDriver;
import com.orangehrm.utilities.LoggerManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;

public class HomePage {
    private ActionDriver actionDriver;
    private By adminTab = By.xpath("//span[text()='Admin']");
    private By userIDBtn = By.className("oxd-userdropdown-name");
    private By logoutBtn = By.xpath("//a[text()='Logout']");
    private By orangeHRMLogo = By.xpath("//div[@class='oxd-brand-banner']//img");
    private By pimTab = By.xpath("//span[text()='PIM']");
    private By employSearch = By.xpath("//label[text()='Employee Name']/parent::div/following-sibling::div/div/div/input");
    private By searchBtn = By.xpath("//button[@type='submit']");
    private By emplFirstAndMiddleName = By.xpath("//div[@class='oxd-table-card']/div/div[3]/div");
    private By emplLastName = By.xpath("//div[@class='oxd-table-card']/div/div[4]");
    public static final Logger logger = LoggerManager.getLogger(HomePage.class);

    public HomePage(ActionDriver actionDriver){
        this.actionDriver = actionDriver;
        logger.info("HomePage ActionDriver: " + actionDriver);
    }

    public boolean isAdminTabVisible(){
        return actionDriver.isDisplayed(adminTab);
    }

    public boolean verifyOrangeHRMlogo(){
        return actionDriver.isDisplayed(orangeHRMLogo);
    }

    public void employeeSearch(String value){
        actionDriver.click(pimTab);
        actionDriver.enterText(employSearch, value);
        actionDriver.click(searchBtn);
        boolean isTextMatched = actionDriver.fluentWaitForTextToBe(emplFirstAndMiddleName, value, 10);
        if (!isTextMatched) {
            logger.warn("Search result may not be updated yet for employee: " + value);
        }
        actionDriver.scrollToElement(emplFirstAndMiddleName);
    }

    public boolean verifyEmployeeFirstName(String employeeFirstNameFromDB){
        return actionDriver.compareText(emplFirstAndMiddleName, employeeFirstNameFromDB);
    }

    public boolean verifyEmployeeLastName(String employeeLastNameFromDB){
        return actionDriver.compareText(emplLastName, employeeLastNameFromDB);
    }

    public void logout(){
        actionDriver.click(userIDBtn);
        actionDriver.click(logoutBtn);
    }
}
