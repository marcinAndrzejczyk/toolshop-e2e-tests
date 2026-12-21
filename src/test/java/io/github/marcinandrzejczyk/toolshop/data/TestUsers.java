package io.github.marcinandrzejczyk.toolshop.data;

import java.time.LocalDate;

public final class TestUsers {

    public static final TestUser CUSTOMER = new TestUser(
            "Jane", "Doe", "customer@practicesoftwaretesting.com", "welcome01", LocalDate.of(1980, 2, 2));

    private TestUsers() {
    }
}
