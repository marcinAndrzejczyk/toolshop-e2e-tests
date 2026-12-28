package io.github.marcinandrzejczyk.toolshop.pages.checkout;

import io.github.marcinandrzejczyk.toolshop.data.PaymentDetails;
import io.github.marcinandrzejczyk.toolshop.data.PaymentDetails.BankTransfer;
import io.github.marcinandrzejczyk.toolshop.data.PaymentDetails.BuyNowPayLater;
import io.github.marcinandrzejczyk.toolshop.data.PaymentDetails.CashOnDelivery;
import io.github.marcinandrzejczyk.toolshop.data.PaymentDetails.CreditCard;
import io.github.marcinandrzejczyk.toolshop.data.PaymentDetails.GiftCard;
import io.github.marcinandrzejczyk.toolshop.pages.BasePage;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class PaymentStep extends BasePage {

    private static final By PAYMENT_METHOD = dataTest("payment-method");
    private static final By BANK_NAME = dataTest("bank_name");
    private static final By ACCOUNT_NAME = dataTest("account_name");
    private static final By ACCOUNT_NUMBER = dataTest("account_number");
    private static final By CARD_NUMBER = dataTest("credit_card_number");
    private static final By EXPIRATION_DATE = dataTest("expiration_date");
    private static final By CVV = dataTest("cvv");
    private static final By CARD_HOLDER = dataTest("card_holder_name");
    private static final By MONTHLY_INSTALLMENTS = dataTest("monthly_installments");
    private static final By GIFT_CARD_NUMBER = dataTest("gift_card_number");
    private static final By VALIDATION_CODE = dataTest("validation_code");
    private static final By VALIDATION_ERRORS = By.cssSelector("app-payment .alert-danger");
    private static final By FINISH = dataTest("finish");
    private static final By PAYMENT_SUCCESS = dataTest("payment-success-message");
    private static final By ORDER_CONFIRMATION = By.id("order-confirmation");
    private static final Pattern INVOICE_NUMBER = Pattern.compile("invoice number is (\\S+?)\\.?$");

    public PaymentStep(WebDriver driver) {
        super(driver);
    }

    public PaymentStep waitUntilLoaded() {
        waitForVisible(PAYMENT_METHOD);
        return this;
    }

    public PaymentStep fillIn(PaymentDetails details) {
        new Select(waitForVisible(PAYMENT_METHOD)).selectByValue(details.method());
        switch (details) {
            case BankTransfer transfer -> {
                type(BANK_NAME, transfer.bankName());
                type(ACCOUNT_NAME, transfer.accountName());
                type(ACCOUNT_NUMBER, transfer.accountNumber());
                leave(ACCOUNT_NUMBER);
            }
            case CashOnDelivery cash -> {
            }
            case CreditCard card -> {
                type(CARD_NUMBER, card.number());
                type(EXPIRATION_DATE, card.expirationDate());
                type(CVV, card.cvv());
                type(CARD_HOLDER, card.holderName());
                leave(CARD_HOLDER);
            }
            case BuyNowPayLater bnpl -> new Select(waitForVisible(MONTHLY_INSTALLMENTS))
                    .selectByValue(String.valueOf(bnpl.monthlyInstallments()));
            case GiftCard giftCard -> {
                type(GIFT_CARD_NUMBER, giftCard.number());
                type(VALIDATION_CODE, giftCard.validationCode());
                leave(VALIDATION_CODE);
            }
        }
        return this;
    }

    public PaymentStep payWith(PaymentDetails details) {
        fillIn(details);
        click(FINISH);
        waitForVisible(PAYMENT_SUCCESS);
        return this;
    }

    public boolean canCheckPayment() {
        return waitForVisible(FINISH).isEnabled();
    }

    public List<String> validationErrors() {
        return driver.findElements(VALIDATION_ERRORS).stream()
                .filter(WebElement::isDisplayed)
                .map(WebElement::getText)
                .map(String::trim)
                .filter(text -> !text.isEmpty())
                .toList();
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

    private void leave(By field) {
        waitForVisible(field).sendKeys(Keys.TAB);
    }
}
