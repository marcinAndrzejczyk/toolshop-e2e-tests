package io.github.marcinandrzejczyk.toolshop.data;

public record Address(
        String countryCode,
        String postalCode,
        String houseNumber,
        String street,
        String city,
        String state) {

    public static Address warsaw() {
        return new Address("PL", "00-001", "1", "Marszałkowska", "Warszawa", "Mazowieckie");
    }
}
