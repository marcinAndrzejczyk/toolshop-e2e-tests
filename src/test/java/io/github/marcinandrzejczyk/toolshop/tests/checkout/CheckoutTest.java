package io.github.marcinandrzejczyk.toolshop.tests.checkout;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.marcinandrzejczyk.toolshop.api.ToolshopApi;
import io.github.marcinandrzejczyk.toolshop.data.Address;
import io.github.marcinandrzejczyk.toolshop.data.Product;
import io.github.marcinandrzejczyk.toolshop.extensions.UiTest;
import io.github.marcinandrzejczyk.toolshop.pages.LoginPage;
import io.github.marcinandrzejczyk.toolshop.pages.ProductPage;
import io.github.marcinandrzejczyk.toolshop.pages.checkout.PaymentStep;
import io.github.marcinandrzejczyk.toolshop.pages.checkout.PaymentStep.PaymentMethod;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

@UiTest
class CheckoutTest {

    private final ToolshopApi api = new ToolshopApi();

    @Test
    @Tag("smoke")
    void registeredUserCanPlaceOrderPaidOnDelivery(WebDriver driver) {
        Product product = api.inStockProducts(1).getFirst();
        new LoginPage(driver).open().loginAs(api.registerNewUser());

        PaymentStep payment = new ProductPage(driver).open(product)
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
