package io.github.marcinandrzejczyk.toolshop.tests.checkout;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Named.named;

import io.github.marcinandrzejczyk.toolshop.api.ToolshopApi;
import io.github.marcinandrzejczyk.toolshop.data.Address;
import io.github.marcinandrzejczyk.toolshop.data.PaymentDetails;
import io.github.marcinandrzejczyk.toolshop.data.PaymentDetails.BankTransfer;
import io.github.marcinandrzejczyk.toolshop.data.PaymentDetails.BuyNowPayLater;
import io.github.marcinandrzejczyk.toolshop.data.PaymentDetails.CashOnDelivery;
import io.github.marcinandrzejczyk.toolshop.data.PaymentDetails.CreditCard;
import io.github.marcinandrzejczyk.toolshop.data.PaymentDetails.GiftCard;
import io.github.marcinandrzejczyk.toolshop.data.Product;
import io.github.marcinandrzejczyk.toolshop.extensions.UiTest;
import io.github.marcinandrzejczyk.toolshop.pages.CartPage;
import io.github.marcinandrzejczyk.toolshop.pages.InvoicesPage;
import io.github.marcinandrzejczyk.toolshop.pages.LoginPage;
import io.github.marcinandrzejczyk.toolshop.pages.ProductPage;
import io.github.marcinandrzejczyk.toolshop.pages.checkout.PaymentStep;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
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
        PaymentStep payment = goToPayment(driver)
                .payWith(new CashOnDelivery());

        assertThat(payment.paymentMessage()).isEqualTo("Payment was successful");
        assertThat(payment.confirmOrder()).matches("INV-\\d+");
    }

    @Test
    @Tag("regression")
    void placedOrderAppearsInInvoiceHistoryWithCartTotal(WebDriver driver) {
        CartPage cart = cartWithProduct(driver);
        BigDecimal cartTotal = cart.total();

        String invoiceNumber = cart.proceedToCheckout()
                .continueAsLoggedInUser()
                .fillIn(Address.warsaw())
                .proceedToPayment()
                .payWith(new CashOnDelivery())
                .confirmOrder();

        assertThat(new InvoicesPage(driver).open().invoices()).singleElement().satisfies(invoice -> {
            assertThat(invoice.number()).isEqualTo(invoiceNumber);
            assertThat(invoice.total()).isEqualByComparingTo(cartTotal);
        });
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validPayments")
    @Tag("regression")
    void orderCanBePaidWithEveryPaymentMethod(PaymentDetails payment, WebDriver driver) {
        String invoiceNumber = goToPayment(driver)
                .payWith(payment)
                .confirmOrder();

        assertThat(invoiceNumber).matches("INV-\\d+");
    }

    static Stream<Named<PaymentDetails>> validPayments() {
        String expiration = YearMonth.now().plusYears(2).format(DateTimeFormatter.ofPattern("MM/yyyy"));
        return Stream.of(
                named("bank transfer", new BankTransfer("Test Bank", "Jane Doe", "1234567890")),
                named("cash on delivery", new CashOnDelivery()),
                named("credit card", new CreditCard("1111-2222-3333-4444", expiration, "123", "Jane Doe")),
                named("buy now pay later", new BuyNowPayLater(6)),
                named("gift card", new GiftCard("ABCD1234EFGH5678", "AB12")));
    }

    private PaymentStep goToPayment(WebDriver driver) {
        return cartWithProduct(driver)
                .proceedToCheckout()
                .continueAsLoggedInUser()
                .fillIn(Address.warsaw())
                .proceedToPayment();
    }

    private CartPage cartWithProduct(WebDriver driver) {
        return new ProductPage(driver).open(product)
                .addToCart()
                .navBar()
                .goToCart();
    }
}
