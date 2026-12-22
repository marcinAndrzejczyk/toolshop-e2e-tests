package io.github.marcinandrzejczyk.toolshop.pages;

import io.github.marcinandrzejczyk.toolshop.config.TestConfig;
import io.github.marcinandrzejczyk.toolshop.data.TestUser;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By EMAIL = dataTest("email");
    private static final By PASSWORD = dataTest("password");
    private static final By SUBMIT = dataTest("login-submit");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(TestConfig.baseUrl() + "/auth/login");
        waitForVisible(EMAIL);
        return this;
    }

    public AccountPage loginAs(TestUser user) {
        type(EMAIL, user.email());
        type(PASSWORD, user.password());
        click(SUBMIT);
        return new AccountPage(driver).waitUntilLoaded();
    }
}
