package io.github.marcinandrzejczyk.toolshop.tests.checkout;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;

import io.github.marcinandrzejczyk.toolshop.api.ToolshopApi;
import io.github.marcinandrzejczyk.toolshop.data.Address;
import io.github.marcinandrzejczyk.toolshop.data.PaymentDetails;
import io.github.marcinandrzejczyk.toolshop.data.PaymentDetails.BankTransfer;
import io.github.marcinandrzejczyk.toolshop.data.PaymentDetails.CreditCard;
import io.github.marcinandrzejczyk.toolshop.data.PaymentDetails.GiftCard;
import io.github.marcinandrzejczyk.toolshop.extensions.UiTest;
import io.github.marcinandrzejczyk.toolshop.pages.LoginPage;
import io.github.marcinandrzejczyk.toolshop.pages.ProductPage;
import io.github.marcinandrzejczyk.toolshop.pages.checkout.PaymentStep;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.WebDriver;

@UiTest
class PaymentValidationTest {

    private static final String VALID_EXPIRATION =
            YearMonth.now().plusYears(2).format(DateTimeFormatter.ofPattern("MM/yyyy"));
    private static final CreditCard CARD_HOLDER_WITH_DIGITS =
            new CreditCard("1111-2222-3333-4444", VALID_EXPIRATION, "123", "J4ne Doe");

    private final ToolshopApi api = new ToolshopApi();

    @ParameterizedTest
    @MethodSource("invalidPayments")
    @Tag("regression")
    void invalidPaymentDetailsAreRejected(PaymentDetails payment, String expectedError, WebDriver driver) {
        PaymentStep step = goToPaymentAsNewCustomer(driver).fillIn(payment);

        assertThat(step.validationErrors()).containsExactly(expectedError);
        assertThat(step.canCheckPayment()).isFalse();
    }

    @Test
    @Tag("regression")
    void cardHolderWithDigitsCannotBeSubmitted(WebDriver driver) {
        PaymentStep step = goToPaymentAsNewCustomer(driver).fillIn(CARD_HOLDER_WITH_DIGITS);

        assertThat(step.canCheckPayment()).isFalse();
    }

    @Test
    @Tag("regression")
    @Disabled("Known bug #1: card holder pattern error renders an empty message")
    void cardHolderWithDigitsShowsValidationMessage(WebDriver driver) {
        PaymentStep step = goToPaymentAsNewCustomer(driver).fillIn(CARD_HOLDER_WITH_DIGITS);

        assertThat(step.validationErrors()).containsExactly("Only letters and spaces are allowed.");
    }

    static Stream<Arguments> invalidPayments() {
        return Stream.of(
                argumentSet("bank name with digits",
                        new BankTransfer("Bank 123", "Jane Doe", "1234567890"),
                        "Bank name can only contain letters and spaces."),
                argumentSet("account number with hyphens",
                        new BankTransfer("Test Bank", "Jane Doe", "12-34-56"),
                        "Account number must be numeric."),
                argumentSet("card number without hyphens",
                        new CreditCard("1111222233334444", VALID_EXPIRATION, "123", "Jane Doe"),
                        "Invalid card number format."),
                argumentSet("card expired",
                        new CreditCard("1111-2222-3333-4444", "01/2020", "123", "Jane Doe"),
                        "Expiration date must be in the future."),
                argumentSet("cvv too short",
                        new CreditCard("1111-2222-3333-4444", VALID_EXPIRATION, "12", "Jane Doe"),
                        "CVV must be 3 or 4 digits."),
                argumentSet("gift card number too short",
                        new GiftCard("ABC123", "AB12"),
                        "Please enter a valid gift card number: exactly 16 letters and/or digits."),
                argumentSet("validation code too short",
                        new GiftCard("ABCD1234EFGH5678", "A1"),
                        "Please enter a valid validation code: exactly 4 letters and/or digits."));
    }

    private PaymentStep goToPaymentAsNewCustomer(WebDriver driver) {
        new LoginPage(driver).open().loginAs(api.registerNewUser());
        return new ProductPage(driver).open(api.inStockProducts(1).getFirst())
                .addToCart()
                .navBar()
                .goToCart()
                .proceedToCheckout()
                .continueAsLoggedInUser()
                .fillIn(Address.warsaw())
                .proceedToPayment();
    }
}
