package io.github.marcinandrzejczyk.toolshop.pages.components;

import io.github.marcinandrzejczyk.toolshop.pages.BasePage;
import io.github.marcinandrzejczyk.toolshop.pages.CartPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class NavBar extends BasePage {

    private static final By USER_MENU = dataTest("nav-menu");
    private static final By CART_LINK = dataTest("nav-cart");
    private static final By CART_QUANTITY = dataTest("cart-quantity");

    public NavBar(WebDriver driver) {
        super(driver);
    }

    public String loggedInUserName() {
        return waitForVisible(USER_MENU).getText().trim();
    }

    public int cartQuantity() {
        return Integer.parseInt(waitForVisible(CART_QUANTITY).getText().trim());
    }

    public CartPage goToCart() {
        click(CART_LINK);
        return new CartPage(driver).waitUntilLoaded();
    }
}
