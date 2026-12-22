package io.github.marcinandrzejczyk.toolshop.tests.cart;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.marcinandrzejczyk.toolshop.extensions.UiTest;
import io.github.marcinandrzejczyk.toolshop.pages.CartPage;
import io.github.marcinandrzejczyk.toolshop.pages.CartPage.CartLine;
import io.github.marcinandrzejczyk.toolshop.pages.HomePage;
import io.github.marcinandrzejczyk.toolshop.pages.ProductPage;
import java.math.BigDecimal;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

@UiTest
class CartTest {

    private static final String PRODUCT = "Combination Pliers";
    private static final String OTHER_PRODUCT = "Slip Joint Pliers";

    @Test
    @Tag("smoke")
    void addedProductAppearsInCartWithLineTotal(WebDriver driver) {
        ProductPage product = new HomePage(driver).open()
                .openProduct(PRODUCT)
                .setQuantity(2)
                .addToCart();
        BigDecimal expectedTotal = product.unitPrice().multiply(BigDecimal.valueOf(2));

        assertThat(product.navBar().cartQuantity()).isEqualTo(2);

        CartPage cart = product.navBar().goToCart();

        assertThat(cart.lines()).singleElement().satisfies(line -> {
            assertThat(line.product()).isEqualTo(PRODUCT);
            assertThat(line.quantity()).isEqualTo(2);
            assertThat(line.lineTotal()).isEqualByComparingTo(expectedTotal);
        });
        assertThat(cart.total()).isEqualByComparingTo(expectedTotal);
    }

    @Test
    @Tag("regression")
    void cartTotalIsSumOfLineTotals(WebDriver driver) {
        new HomePage(driver).open().openProduct(PRODUCT).addToCart();
        new HomePage(driver).open().openProduct(OTHER_PRODUCT).addToCart();

        CartPage cart = new CartPage(driver).open();
        BigDecimal sumOfLines = cart.lines().stream()
                .map(CartLine::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertThat(cart.lines()).hasSize(2);
        assertThat(cart.total()).isEqualByComparingTo(sumOfLines);
    }

    @Test
    @Tag("regression")
    void removingLastProductEmptiesCart(WebDriver driver) {
        new HomePage(driver).open().openProduct(PRODUCT).addToCart();

        CartPage cart = new CartPage(driver).open().removeLine(PRODUCT);

        assertThat(cart.isEmpty()).isTrue();
    }
}
