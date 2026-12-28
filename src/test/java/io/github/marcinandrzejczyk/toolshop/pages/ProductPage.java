package io.github.marcinandrzejczyk.toolshop.pages;

import io.github.marcinandrzejczyk.toolshop.config.TestConfig;
import io.github.marcinandrzejczyk.toolshop.data.Product;
import io.github.marcinandrzejczyk.toolshop.pages.components.NavBar;
import io.github.marcinandrzejczyk.toolshop.support.Prices;
import java.math.BigDecimal;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ProductPage extends BasePage {

    private static final By NAME = dataTest("product-name");
    private static final By UNIT_PRICE = dataTest("unit-price");
    private static final By QUANTITY = dataTest("quantity");
    private static final By INCREASE_QUANTITY = dataTest("increase-quantity");
    private static final By ADD_TO_CART = dataTest("add-to-cart");
    private static final By OUT_OF_STOCK = dataTest("out-of-stock");
    private static final By SUCCESS_TOAST = By.cssSelector(".toast-success");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public ProductPage open(Product product) {
        driver.get(TestConfig.baseUrl() + "/product/" + product.id());
        return waitUntilLoaded();
    }

    public ProductPage waitUntilLoaded() {
        waitForVisible(NAME);
        waitForVisible(ADD_TO_CART);
        return this;
    }

    public String name() {
        return waitForVisible(NAME).getText().trim();
    }

    public BigDecimal unitPrice() {
        return Prices.parse(waitForVisible(UNIT_PRICE).getText());
    }

    public ProductPage setQuantity(int quantity) {
        for (int current = 1; current < quantity; current++) {
            click(INCREASE_QUANTITY);
            wait.until(ExpectedConditions.domPropertyToBe(
                    waitForVisible(QUANTITY), "value", String.valueOf(current + 1)));
        }
        return this;
    }

    public ProductPage addToCart() {
        click(ADD_TO_CART);
        waitForVisible(SUCCESS_TOAST);
        return this;
    }

    public boolean isOutOfStock() {
        return driver.findElements(OUT_OF_STOCK).stream().anyMatch(WebElement::isDisplayed);
    }

    public boolean canAddToCart() {
        return waitForVisible(ADD_TO_CART).isEnabled();
    }

    public boolean canChangeQuantity() {
        return waitForVisible(QUANTITY).isEnabled()
                && waitForVisible(INCREASE_QUANTITY).isEnabled();
    }

    public NavBar navBar() {
        return new NavBar(driver);
    }
}
