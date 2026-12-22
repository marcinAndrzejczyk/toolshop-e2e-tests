package io.github.marcinandrzejczyk.toolshop.pages.checkout;

import io.github.marcinandrzejczyk.toolshop.pages.BasePage;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class PaymentStep extends BasePage {

    private static final By PAYMENT_METHOD = dataTest("payment-method");
    private static final By FINISH = dataTest("finish");
    private static final By PAYMENT_SUCCESS = dataTest("payment-success-message");
    private static final By ORDER_CONFIRMATION = By.id("order-confirmation");
    private static final Pattern INVOICE_NUMBER = Pattern.compile("invoice number is (\\S+?)\\.?$");

    public enum PaymentMethod {
        BANK_TRANSFER("bank-transfer"),
        CASH_ON_DELIVERY("cash-on-delivery"),
        CREDIT_CARD("credit-card"),
        BUY_NOW_PAY_LATER("buy-now-pay-later"),
        GIFT_CARD("gift-card");

        private final String value;

        PaymentMethod(String value) {
            this.value = value;
        }
    }

    public PaymentStep(WebDriver driver) {
        super(driver);
    }

    public PaymentStep waitUntilLoaded() {
        waitForVisible(PAYMENT_METHOD);
        return this;
    }

    public PaymentStep payWith(PaymentMethod method) {
        new Select(waitForVisible(PAYMENT_METHOD)).selectByValue(method.value);
        click(FINISH);
        waitForVisible(PAYMENT_SUCCESS);
        return this;
    }

    public String paymentMessage() {
        return waitForVisible(PAYMENT_SUCCESS).getText().trim();
    }

    public String confirmOrder() {
        wait.until(ExpectedConditions.textToBe(FINISH, "Confirm"));
        click(FINISH);
        wait.until(ExpectedConditions.textMatches(ORDER_CONFIRMATION, INVOICE_NUMBER));
        Matcher matcher = INVOICE_NUMBER.matcher(driver.findElement(ORDER_CONFIRMATION).getText().trim());
        if (!matcher.find()) {
            throw new IllegalStateException("Invoice number not found in order confirmation");
        }
        return matcher.group(1);
    }
}
