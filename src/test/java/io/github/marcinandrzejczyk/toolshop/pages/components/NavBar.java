package io.github.marcinandrzejczyk.toolshop.pages.components;

import io.github.marcinandrzejczyk.toolshop.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class NavBar extends BasePage {

    private static final By USER_MENU = dataTest("nav-menu");

    public NavBar(WebDriver driver) {
        super(driver);
    }

    public String loggedInUserName() {
        return waitForVisible(USER_MENU).getText().trim();
    }
}
