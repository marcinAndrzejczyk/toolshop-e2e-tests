package io.github.marcinandrzejczyk.toolshop.tests.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.marcinandrzejczyk.toolshop.api.ToolshopApi;
import io.github.marcinandrzejczyk.toolshop.extensions.UiTest;
import io.github.marcinandrzejczyk.toolshop.pages.HomePage;
import io.github.marcinandrzejczyk.toolshop.pages.ProductPage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

@UiTest
class CatalogNegativeTest {

    private final ToolshopApi api = new ToolshopApi();

    @Test
    @Tag("regression")
    void searchWithoutMatchesShowsNoResultsMessage(WebDriver driver) {
        HomePage home = new HomePage(driver).open().searchFor("nonexistent-tool-xyz");

        assertThat(home.noResultsMessage()).isEqualTo("There are no products found.");
        assertThat(home.hasProducts()).isFalse();
    }

    @Test
    @Tag("regression")
    void outOfStockProductCannotBeAddedToCart(WebDriver driver) {
        ProductPage product = new ProductPage(driver).open(api.outOfStockProduct());

        assertThat(product.isOutOfStock()).isTrue();
        assertThat(product.canAddToCart()).isFalse();
        assertThat(product.canChangeQuantity()).isFalse();
    }
}
