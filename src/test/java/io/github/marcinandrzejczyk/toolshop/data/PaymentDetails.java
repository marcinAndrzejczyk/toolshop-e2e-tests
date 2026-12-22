package io.github.marcinandrzejczyk.toolshop.data;

public sealed interface PaymentDetails {

    String method();

    record BankTransfer(String bankName, String accountName, String accountNumber) implements PaymentDetails {
        public String method() {
            return "bank-transfer";
        }
    }

    record CashOnDelivery() implements PaymentDetails {
        public String method() {
            return "cash-on-delivery";
        }
    }

    record CreditCard(String number, String expirationDate, String cvv, String holderName) implements PaymentDetails {
        public String method() {
            return "credit-card";
        }
    }

    record BuyNowPayLater(int monthlyInstallments) implements PaymentDetails {
        public String method() {
            return "buy-now-pay-later";
        }
    }

    record GiftCard(String number, String validationCode) implements PaymentDetails {
        public String method() {
            return "gift-card";
        }
    }
}
