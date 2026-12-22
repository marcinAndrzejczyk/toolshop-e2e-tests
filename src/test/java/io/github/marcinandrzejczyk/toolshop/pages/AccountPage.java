package io.github.marcinandrzejczyk.toolshop.pages;

import io.github.marcinandrzejczyk.toolshop.pages.components.NavBar;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class AccountPage extends BasePage {

    private static final By PAGE_TITLE = dataTest("page-title");

    public AccountPage(WebDriver driver) {
        super(driver);
    }

    public AccountPage waitUntilLoaded() {
        wait.until(ExpectedConditions.urlContains("/account"));
        waitForVisible(PAGE_TITLE);
        return this;
    }

    public String title() {
        return waitForVisible(PAGE_TITLE).getText().trim();
    }

    public NavBar navBar() {
        return new NavBar(driver);
    }
}
