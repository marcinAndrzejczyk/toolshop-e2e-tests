package io.github.marcinandrzejczyk.toolshop.support;

import java.math.BigDecimal;

public final class Prices {

    private Prices() {
    }

    public static BigDecimal parse(String text) {
        String digits = text.replace("$", "").replace("\u00A0", "").replace(",", "").trim();
        return new BigDecimal(digits);
    }
}
