package io.github.marcinandrzejczyk.toolshop.tests.checkout;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.marcinandrzejczyk.toolshop.api.ToolshopApi;
import io.github.marcinandrzejczyk.toolshop.data.Address;
import io.github.marcinandrzejczyk.toolshop.data.TestUser;
import io.github.marcinandrzejczyk.toolshop.extensions.UiTest;
import io.github.marcinandrzejczyk.toolshop.pages.HomePage;
import io.github.marcinandrzejczyk.toolshop.pages.LoginPage;
import io.github.marcinandrzejczyk.toolshop.pages.checkout.PaymentStep;
import io.github.marcinandrzejczyk.toolshop.pages.checkout.PaymentStep.PaymentMethod;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

@UiTest
class CheckoutTest {

    private static final String PRODUCT = "Combination Pliers";

    private final ToolshopApi api = new ToolshopApi();

    @Test
    @Tag("smoke")
    void registeredUserCanPlaceOrderPaidOnDelivery(WebDriver driver) {
        TestUser user = api.registerNewUser();
        new LoginPage(driver).open().loginAs(user);

        PaymentStep payment = new HomePage(driver).open()
                .openProduct(PRODUCT)
                .addToCart()
                .navBar()
                .goToCart()
                .proceedToCheckout()
                .continueAsLoggedInUser()
                .fillIn(Address.warsaw())
                .proceedToPayment()
                .payWith(PaymentMethod.CASH_ON_DELIVERY);

        assertThat(payment.paymentMessage()).isEqualTo("Payment was successful");
        assertThat(payment.confirmOrder()).matches("INV-\\d+");
    }
}
