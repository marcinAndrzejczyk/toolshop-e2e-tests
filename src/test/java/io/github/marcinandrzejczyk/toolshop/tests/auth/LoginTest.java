package io.github.marcinandrzejczyk.toolshop.tests.auth;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.marcinandrzejczyk.toolshop.api.ToolshopApi;
import io.github.marcinandrzejczyk.toolshop.data.TestUser;
import io.github.marcinandrzejczyk.toolshop.data.TestUsers;
import io.github.marcinandrzejczyk.toolshop.extensions.UiTest;
import io.github.marcinandrzejczyk.toolshop.pages.AccountPage;
import io.github.marcinandrzejczyk.toolshop.pages.LoginPage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

@UiTest
class LoginTest {

    private final ToolshopApi api = new ToolshopApi();

    @Test
    @Tag("smoke")
    void customerCanLogIn(WebDriver driver) {
        AccountPage account = new LoginPage(driver).open().loginAs(TestUsers.CUSTOMER);

        assertThat(account.title()).isEqualTo("My account");
    }

    @Test
    @Tag("regression")
    void newUserSeesTheirNameAfterLogin(WebDriver driver) {
        TestUser user = api.registerNewUser();

        AccountPage account = new LoginPage(driver).open().loginAs(user);

        assertThat(account.navBar().loggedInUserName())
                .isEqualTo(user.firstName() + " " + user.lastName());
    }
}
