package io.github.marcinandrzejczyk.toolshop.tests.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.marcinandrzejczyk.toolshop.extensions.UiTest;
import io.github.marcinandrzejczyk.toolshop.pages.HomePage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

@UiTest
@Tag("smoke")
class HomePageTest {

    @Test
    void homePageListsProducts(WebDriver driver) {
        HomePage home = new HomePage(driver).open();

        assertThat(driver.getTitle()).contains("Toolshop");
        assertThat(home.productNames())
                .isNotEmpty()
                .allSatisfy(name -> assertThat(name).isNotBlank());
    }
}
