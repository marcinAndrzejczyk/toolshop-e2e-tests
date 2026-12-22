package io.github.marcinandrzejczyk.toolshop.tests.checkout;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.marcinandrzejczyk.toolshop.api.ToolshopApi;
import io.github.marcinandrzejczyk.toolshop.data.Address;
import io.github.marcinandrzejczyk.toolshop.data.Product;
import io.github.marcinandrzejczyk.toolshop.extensions.UiTest;
import io.github.marcinandrzejczyk.toolshop.pages.CartPage;
import io.github.marcinandrzejczyk.toolshop.pages.InvoicesPage;
import io.github.marcinandrzejczyk.toolshop.pages.LoginPage;
import io.github.marcinandrzejczyk.toolshop.pages.ProductPage;
import io.github.marcinandrzejczyk.toolshop.pages.checkout.PaymentStep;
import io.github.marcinandrzejczyk.toolshop.pages.checkout.PaymentStep.PaymentMethod;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

@UiTest
class CheckoutTest {

    private final ToolshopApi api = new ToolshopApi();

    private Product product;

    @BeforeEach
    void logInAsNewCustomer(WebDriver driver) {
        product = api.inStockProducts(1).getFirst();
        new LoginPage(driver).open().loginAs(api.registerNewUser());
    }

    @Test
    @Tag("smoke")
    void registeredUserCanPlaceOrderPaidOnDelivery(WebDriver driver) {
        PaymentStep payment = cartWith(driver, product)
                .proceedToCheckout()
                .continueAsLoggedInUser()
                .fillIn(Address.warsaw())
                .proceedToPayment()
                .payWith(PaymentMethod.CASH_ON_DELIVERY);

        assertThat(payment.paymentMessage()).isEqualTo("Payment was successful");
        assertThat(payment.confirmOrder()).matches("INV-\\d+");
    }

    @Test
    @Tag("regression")
    void placedOrderAppearsInInvoiceHistoryWithCartTotal(WebDriver driver) {
        CartPage cart = cartWith(driver, product);
        BigDecimal cartTotal = cart.total();

        String invoiceNumber = cart.proceedToCheckout()
                .continueAsLoggedInUser()
                .fillIn(Address.warsaw())
                .proceedToPayment()
                .payWith(PaymentMethod.CASH_ON_DELIVERY)
                .confirmOrder();

        assertThat(new InvoicesPage(driver).open().invoices()).singleElement().satisfies(invoice -> {
            assertThat(invoice.number()).isEqualTo(invoiceNumber);
            assertThat(invoice.total()).isEqualByComparingTo(cartTotal);
        });
    }

    private static CartPage cartWith(WebDriver driver, Product product) {
        return new ProductPage(driver).open(product)
                .addToCart()
                .navBar()
                .goToCart();
    }
}
