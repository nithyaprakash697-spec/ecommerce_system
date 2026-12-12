package com.ecommerce.payment;

import com.ecommerce.exceptions.PaymentFailedException;

/**
 * Payment by credit or debit card.
 *
 * <p>For safety, the full card number is checked in the constructor and then
 * thrown away. Only the last four digits are kept for display.</p>
 */
public class CardPayment extends PaymentMethod {

    private static final int CARD_NUMBER_LENGTH = 16;

    private final String cardHolderName;
    private final String lastFourDigits;
    private final boolean isCardNumberValid;

    /**
     * @param cardNumber     16 digits, spaces allowed
     * @param cardHolderName name printed on the card
     */
    public CardPayment(String cardNumber, String cardHolderName) {
        super("Card");
        String digitsOnly = (cardNumber == null) ? "" : cardNumber.replace(" ", "");
        this.isCardNumberValid = digitsOnly.matches("\\d{" + CARD_NUMBER_LENGTH + "}");
        this.lastFourDigits = isCardNumberValid ? digitsOnly.substring(CARD_NUMBER_LENGTH - 4) : "????";
        this.cardHolderName = cardHolderName;
    }

    @Override
    protected void validate(double amount) throws PaymentFailedException {
        if (!isCardNumberValid) {
            throw new PaymentFailedException("card number must contain exactly "
                    + CARD_NUMBER_LENGTH + " digits.");
        }
        if (cardHolderName == null || cardHolderName.trim().isEmpty()) {
            throw new PaymentFailedException("card holder name is required.");
        }
    }

    @Override
    public String getMaskedDetails() {
        return "Card ending " + lastFourDigits + " (" + cardHolderName + ")";
    }
}
