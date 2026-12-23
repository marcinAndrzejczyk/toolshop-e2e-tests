package io.github.marcinandrzejczyk.toolshop.pages;

import io.github.marcinandrzejczyk.toolshop.config.TestConfig;
import io.github.marcinandrzejczyk.toolshop.pages.checkout.SignInStep;
import io.github.marcinandrzejczyk.toolshop.support.Prices;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CartPage extends BasePage {

    private static final By LINE_ROWS = By.xpath("//tr[.//*[@data-test='product-title']]");
    private static final By PRODUCT_TITLE = dataTest("product-title");
    private static final By QUANTITY = dataTest("product-quantity");
    private static final By UNIT_PRICE = dataTest("product-price");
    private static final By LINE_PRICE = dataTest("line-price");
    private static final By REMOVE_BUTTON = By.cssSelector("a.btn-danger");
    private static final By SUBTOTAL = dataTest("cart-subtotal");
    private static final By DISCOUNT = dataTest("cart-discount");
    private static final By ECO_DISCOUNT = dataTest("cart-eco-discount");
    private static final By CART_TOTAL = dataTest("cart-total");
    private static final By PROCEED = dataTest("proceed-1");
    private static final By EMPTY_MESSAGE = By.xpath("//p[contains(normalize-space(), 'The cart is empty')]");

    public record CartLine(String product, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
    }

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage open() {
        driver.get(TestConfig.baseUrl() + "/checkout");
        return waitUntilLoaded();
    }

    public CartPage waitUntilLoaded() {
        wait.until(ExpectedConditions.urlContains("/checkout"));
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(PRODUCT_TITLE),
                ExpectedConditions.visibilityOfElementLocated(EMPTY_MESSAGE)));
        return this;
    }

    public List<CartLine> lines() {
        return driver.findElements(LINE_ROWS).stream()
                .map(this::toLine)
                .toList();
    }

    public BigDecimal total() {
        return Prices.parse(waitForVisible(CART_TOTAL).getText());
    }

    public BigDecimal subtotal() {
        waitForVisible(CART_TOTAL);
        return amountOf(SUBTOTAL).orElseGet(this::total);
    }

    public BigDecimal discounts() {
        waitForVisible(CART_TOTAL);
        return Stream.of(DISCOUNT, ECO_DISCOUNT)
                .map(this::amountOf)
                .flatMap(Optional::stream)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public CartPage removeLine(String product) {
        WebElement row = rowFor(product);
        row.findElement(REMOVE_BUTTON).click();
        wait.until(ExpectedConditions.stalenessOf(row));
        return this;
    }

    public boolean isEmpty() {
        return !driver.findElements(EMPTY_MESSAGE).isEmpty()
                && driver.findElements(LINE_ROWS).isEmpty();
    }

    public SignInStep proceedToCheckout() {
        click(PROCEED);
        return new SignInStep(driver).waitUntilLoaded();
    }

    private Optional<BigDecimal> amountOf(By locator) {
        return driver.findElements(locator).stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .map(element -> Prices.parse(element.getText().replace("-", "")));
    }

    private WebElement rowFor(String product) {
        return wait.until(d -> d.findElements(LINE_ROWS).stream()
                .filter(row -> cleanText(row.findElement(PRODUCT_TITLE)).equals(product))
                .findFirst()
                .orElse(null));
    }

    private CartLine toLine(WebElement row) {
        return new CartLine(
                cleanText(row.findElement(PRODUCT_TITLE)),
                Integer.parseInt(row.findElement(QUANTITY).getDomProperty("value")),
                Prices.parse(row.findElement(UNIT_PRICE).getText()),
                Prices.parse(row.findElement(LINE_PRICE).getText()));
    }

    private static String cleanText(WebElement element) {
        return element.getText().replace("\u00A0", " ").trim();
    }
}
