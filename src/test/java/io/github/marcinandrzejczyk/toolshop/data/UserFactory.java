package io.github.marcinandrzejczyk.toolshop.data;

import java.time.LocalDate;
import java.util.UUID;
import net.datafaker.Faker;

public final class UserFactory {

    private UserFactory() {
    }

    public static TestUser newUser() {
        Faker faker = new Faker();
        String firstName = lettersOnly(faker.name().firstName(), 40);
        String lastName = lettersOnly(faker.name().lastName(), 20);
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String email = (firstName + "." + lastName + "." + suffix + "@example.com").toLowerCase();
        LocalDate dateOfBirth = LocalDate.now().minusYears(faker.number().numberBetween(20, 70));
        return new TestUser(firstName, lastName, email, strongPassword(), dateOfBirth);
    }

    private static String strongPassword() {
        return "Tsh!" + UUID.randomUUID().toString().replace("-", "").substring(0, 10) + "9a";
    }

    private static String lettersOnly(String value, int maxLength) {
        String letters = value.replaceAll("[^A-Za-z]", "");
        return letters.length() > maxLength ? letters.substring(0, maxLength) : letters;
    }
}
