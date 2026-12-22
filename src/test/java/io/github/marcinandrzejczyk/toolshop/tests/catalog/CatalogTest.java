package io.github.marcinandrzejczyk.toolshop.tests.catalog;

import static io.github.marcinandrzejczyk.toolshop.pages.HomePage.SortOption.NAME_ASC;
import static io.github.marcinandrzejczyk.toolshop.pages.HomePage.SortOption.NAME_DESC;
import static io.github.marcinandrzejczyk.toolshop.pages.HomePage.SortOption.PRICE_ASC;
import static io.github.marcinandrzejczyk.toolshop.pages.HomePage.SortOption.PRICE_DESC;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.marcinandrzejczyk.toolshop.extensions.UiTest;
import io.github.marcinandrzejczyk.toolshop.pages.HomePage;
import java.util.Comparator;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

@UiTest
class CatalogTest {

    @Test
    @Tag("smoke")
    void searchShowsOnlyMatchingProducts(WebDriver driver) {
        HomePage home = new HomePage(driver).open().searchFor("pliers");

        assertThat(home.productNames())
                .isNotEmpty()
                .allSatisfy(name -> assertThat(name).containsIgnoringCase("pliers"));
    }

    @Test
    @Tag("regression")
    void categoryFilterShowsOnlyThatCategory(WebDriver driver) {
        HomePage home = new HomePage(driver).open().filterByCategory("Hammer");

        assertThat(home.productNames())
                .isNotEmpty()
                .allSatisfy(name -> assertThat(name).containsIgnoringCase("hammer"));
    }

    @Test
    @Tag("regression")
    void sortsByNameAscending(WebDriver driver) {
        HomePage home = new HomePage(driver).open().sortBy(NAME_ASC);

        assertThat(home.productNames()).isSortedAccordingTo(String.CASE_INSENSITIVE_ORDER);
    }

    @Test
    @Tag("regression")
    void sortsByNameDescending(WebDriver driver) {
        HomePage home = new HomePage(driver).open().sortBy(NAME_DESC);

        assertThat(home.productNames()).isSortedAccordingTo(String.CASE_INSENSITIVE_ORDER.reversed());
    }

    @Test
    @Tag("regression")
    void sortsByPriceLowToHigh(WebDriver driver) {
        HomePage home = new HomePage(driver).open().sortBy(PRICE_ASC);

        assertThat(home.productPrices()).isSorted();
    }

    @Test
    @Tag("regression")
    void sortsByPriceHighToLow(WebDriver driver) {
        HomePage home = new HomePage(driver).open().sortBy(PRICE_DESC);

        assertThat(home.productPrices()).isSortedAccordingTo(Comparator.reverseOrder());
    }
}
