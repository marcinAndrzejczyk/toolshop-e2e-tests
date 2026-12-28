package io.github.marcinandrzejczyk.toolshop.pages;

import io.github.marcinandrzejczyk.toolshop.config.TestConfig;
import io.github.marcinandrzejczyk.toolshop.support.Prices;
import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class HomePage extends BasePage {

    private static final By PRODUCT_NAMES = dataTest("product-name");
    private static final By PRODUCT_PRICES = dataTest("product-price");
    private static final By SEARCH_QUERY = dataTest("search-query");
    private static final By SEARCH_SUBMIT = dataTest("search-submit");
    private static final By SEARCH_TERM = dataTest("search-term");
    private static final By SORT = dataTest("sort");
    private static final By NO_RESULTS = dataTest("search_completed");

    public enum SortOption {
        NAME_ASC("name,asc"),
        NAME_DESC("name,desc"),
        PRICE_ASC("price,asc"),
        PRICE_DESC("price,desc");

        private final String value;

        SortOption(String value) {
            this.value = value;
        }
    }

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(TestConfig.baseUrl());
        waitForAllVisible(PRODUCT_NAMES);
        return this;
    }

    public HomePage searchFor(String term) {
        List<String> before = currentProductNames();
        type(SEARCH_QUERY, term);
        click(SEARCH_SUBMIT);
        wait.until(ExpectedConditions.textToBe(SEARCH_TERM, term));
        waitForProductsToChange(before);
        return this;
    }

    public HomePage filterByCategory(String category) {
        List<String> before = currentProductNames();
        click(By.xpath("//label[normalize-space()='" + category + "']/input"));
        waitForProductsToChange(before);
        return this;
    }

    public HomePage sortBy(SortOption option) {
        List<String> before = currentProductNames();
        new Select(waitForVisible(SORT)).selectByValue(option.value);
        waitForProductsToChange(before);
        return this;
    }

    public ProductPage openProduct(String name) {
        click(By.xpath("//a[.//*[@data-test='product-name' and normalize-space()='" + name + "']]"));
        return new ProductPage(driver).waitUntilLoaded();
    }

    public String noResultsMessage() {
        return waitForVisible(NO_RESULTS).getText().trim();
    }

    public boolean hasProducts() {
        return !driver.findElements(PRODUCT_NAMES).isEmpty();
    }

    public List<String> productNames() {
        return texts(PRODUCT_NAMES);
    }

    public List<BigDecimal> productPrices() {
        return texts(PRODUCT_PRICES).stream()
                .map(Prices::parse)
                .toList();
    }

    private List<String> texts(By locator) {
        return waitForAllVisible(locator).stream()
                .map(WebElement::getText)
                .map(String::trim)
                .toList();
    }

    private List<String> currentProductNames() {
        return driver.findElements(PRODUCT_NAMES).stream()
                .map(WebElement::getText)
                .toList();
    }

    private void waitForProductsToChange(List<String> before) {
        wait.until(d -> !currentProductNames().equals(before));
    }
}
