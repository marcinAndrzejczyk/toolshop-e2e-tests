package io.github.marcinandrzejczyk.toolshop.pages;

import io.github.marcinandrzejczyk.toolshop.config.TestConfig;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class HomePage extends BasePage {

    private static final By PRODUCT_NAMES = dataTest("product-name");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(TestConfig.baseUrl());
        waitForAllVisible(PRODUCT_NAMES);
        return this;
    }

    public List<String> productNames() {
        return waitForAllVisible(PRODUCT_NAMES).stream()
                .map(WebElement::getText)
                .toList();
    }
}
