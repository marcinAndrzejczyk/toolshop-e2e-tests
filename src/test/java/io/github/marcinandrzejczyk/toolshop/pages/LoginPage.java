package io.github.marcinandrzejczyk.toolshop.pages;

import io.github.marcinandrzejczyk.toolshop.config.TestConfig;
import io.github.marcinandrzejczyk.toolshop.data.TestUser;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By EMAIL = dataTest("email");
    private static final By PASSWORD = dataTest("password");
    private static final By SUBMIT = dataTest("login-submit");
    private static final By LOGIN_ERROR = dataTest("login-error");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(TestConfig.baseUrl() + "/auth/login");
        waitForVisible(EMAIL);
        return this;
    }

    public AccountPage loginAs(TestUser user) {
        submit(user.email(), user.password());
        return new AccountPage(driver).waitUntilLoaded();
    }

    public LoginPage attemptLogin(String email, String password) {
        submit(email, password);
        waitForVisible(LOGIN_ERROR);
        return this;
    }

    public String errorMessage() {
        return waitForVisible(LOGIN_ERROR).getText().trim();
    }

    public boolean isDisplayed() {
        return driver.getCurrentUrl().contains("/auth/login")
                && !driver.findElements(EMAIL).isEmpty();
    }

    private void submit(String email, String password) {
        type(EMAIL, email);
        type(PASSWORD, password);
        click(SUBMIT);
    }
}
