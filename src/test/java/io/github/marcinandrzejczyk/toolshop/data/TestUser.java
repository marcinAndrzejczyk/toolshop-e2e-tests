package io.github.marcinandrzejczyk.toolshop.data;

import java.time.LocalDate;

public record TestUser(
        String firstName,
        String lastName,
        String email,
        String password,
        LocalDate dateOfBirth) {
}
