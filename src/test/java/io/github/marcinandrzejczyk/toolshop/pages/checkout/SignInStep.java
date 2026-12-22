package io.github.marcinandrzejczyk.toolshop.pages.checkout;

import io.github.marcinandrzejczyk.toolshop.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class SignInStep extends BasePage {

    private static final By PROCEED_AS_LOGGED_IN = dataTest("proceed-2");

    public SignInStep(WebDriver driver) {
        super(driver);
    }

    public SignInStep waitUntilLoaded() {
        waitForVisible(PROCEED_AS_LOGGED_IN);
        return this;
    }

    public BillingAddressStep continueAsLoggedInUser() {
        click(PROCEED_AS_LOGGED_IN);
        return new BillingAddressStep(driver).waitUntilLoaded();
    }
}
