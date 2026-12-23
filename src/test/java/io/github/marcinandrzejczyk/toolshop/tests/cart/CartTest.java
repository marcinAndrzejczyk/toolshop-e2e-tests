package io.github.marcinandrzejczyk.toolshop.tests.cart;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.marcinandrzejczyk.toolshop.api.ToolshopApi;
import io.github.marcinandrzejczyk.toolshop.data.Product;
import io.github.marcinandrzejczyk.toolshop.extensions.UiTest;
import io.github.marcinandrzejczyk.toolshop.pages.CartPage;
import io.github.marcinandrzejczyk.toolshop.pages.CartPage.CartLine;
import io.github.marcinandrzejczyk.toolshop.pages.ProductPage;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

@UiTest
class CartTest {

    private final ToolshopApi api = new ToolshopApi();

    @Test
    @Tag("smoke")
    void addedProductAppearsInCartWithLineTotal(WebDriver driver) {
        Product product = api.inStockProducts(1).getFirst();

        ProductPage productPage = new ProductPage(driver).open(product)
                .setQuantity(2)
                .addToCart();
        BigDecimal expectedLineTotal = productPage.unitPrice().multiply(BigDecimal.valueOf(2));

        assertThat(productPage.navBar().cartQuantity()).isEqualTo(2);

        CartPage cart = productPage.navBar().goToCart();

        assertThat(cart.lines()).singleElement().satisfies(line -> {
            assertThat(line.product()).isEqualTo(product.name());
            assertThat(line.quantity()).isEqualTo(2);
            assertThat(line.lineTotal()).isEqualByComparingTo(expectedLineTotal);
        });
        assertThat(cart.subtotal()).isEqualByComparingTo(expectedLineTotal);
        assertThat(cart.total()).isEqualByComparingTo(cart.subtotal().subtract(cart.discounts()));
    }

    @Test
    @Tag("regression")
    void cartTotalIsSubtotalOfLinesMinusDiscounts(WebDriver driver) {
        List<Product> products = api.inStockProducts(2);
        products.forEach(product -> new ProductPage(driver).open(product).addToCart());

        CartPage cart = new CartPage(driver).open();
        BigDecimal sumOfLines = cart.lines().stream()
                .map(CartLine::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertThat(cart.lines()).hasSize(2);
        assertThat(cart.subtotal()).isEqualByComparingTo(sumOfLines);
        assertThat(cart.total()).isEqualByComparingTo(cart.subtotal().subtract(cart.discounts()));
    }

    @Test
    @Tag("regression")
    void removingLastProductEmptiesCart(WebDriver driver) {
        Product product = api.inStockProducts(1).getFirst();
        new ProductPage(driver).open(product).addToCart();

        CartPage cart = new CartPage(driver).open().removeLine(product.name());

        assertThat(cart.isEmpty()).isTrue();
    }
}
