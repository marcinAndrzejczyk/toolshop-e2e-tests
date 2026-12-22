package io.github.marcinandrzejczyk.toolshop.pages;

import io.github.marcinandrzejczyk.toolshop.config.TestConfig;
import io.github.marcinandrzejczyk.toolshop.support.Prices;
import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class InvoicesPage extends BasePage {

    private static final By PAGE_TITLE = dataTest("page-title");
    private static final By ROWS = By.cssSelector("table.table-hover tbody tr");
    private static final By CELLS = By.tagName("td");

    public record Invoice(String number, String billingStreet, String date, BigDecimal total) {
    }

    public InvoicesPage(WebDriver driver) {
        super(driver);
    }

    public InvoicesPage open() {
        driver.get(TestConfig.baseUrl() + "/account/invoices");
        return waitUntilLoaded();
    }

    public InvoicesPage waitUntilLoaded() {
        wait.until(ExpectedConditions.urlContains("/account/invoices"));
        waitForVisible(PAGE_TITLE);
        waitForAllVisible(ROWS);
        return this;
    }

    public List<Invoice> invoices() {
        return driver.findElements(ROWS).stream()
                .map(InvoicesPage::toInvoice)
                .toList();
    }

    private static Invoice toInvoice(WebElement row) {
        List<WebElement> cells = row.findElements(CELLS);
        return new Invoice(
                cells.get(0).getText().trim(),
                cells.get(1).getText().trim(),
                cells.get(2).getText().trim(),
                Prices.parse(cells.get(3).getText()));
    }
}
