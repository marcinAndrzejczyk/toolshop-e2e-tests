package io.github.marcinandrzejczyk.toolshop.tests.api;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.marcinandrzejczyk.toolshop.api.ToolshopApi;
import io.github.marcinandrzejczyk.toolshop.data.TestUser;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("api")
class ToolshopApiTest {

    private final ToolshopApi api = new ToolshopApi();

    @Test
    void newUserCanRegisterAndLogIn() {
        TestUser user = api.registerNewUser();

        assertThat(api.login(user)).isNotBlank();
    }
}
