package io.github.marcinandrzejczyk.toolshop.pages.checkout;

import io.github.marcinandrzejczyk.toolshop.data.Address;
import io.github.marcinandrzejczyk.toolshop.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class BillingAddressStep extends BasePage {

    private static final By COUNTRY = dataTest("country");
    private static final By POSTAL_CODE = dataTest("postal_code");
    private static final By HOUSE_NUMBER = dataTest("house_number");
    private static final By STREET = dataTest("street");
    private static final By CITY = dataTest("city");
    private static final By STATE = dataTest("state");
    private static final By PROCEED = dataTest("proceed-3");

    public BillingAddressStep(WebDriver driver) {
        super(driver);
    }

    public BillingAddressStep waitUntilLoaded() {
        waitForVisible(COUNTRY);
        return this;
    }

    public BillingAddressStep fillIn(Address address) {
        new Select(waitForVisible(COUNTRY)).selectByValue(address.countryCode());
        type(POSTAL_CODE, address.postalCode());
        type(HOUSE_NUMBER, address.houseNumber());
        type(STREET, address.street());
        type(CITY, address.city());
        type(STATE, address.state());
        return this;
    }

    public PaymentStep proceedToPayment() {
        click(PROCEED);
        return new PaymentStep(driver).waitUntilLoaded();
    }
}
