package com.ecommerce.payment;

import com.ecommerce.exceptions.PaymentFailedException;

/**
 * Payment through a UPI ID such as {@code name@bank}.
 */
public class UpiPayment extends PaymentMethod {

    private final String upiId;

    /**
     * @param upiId the customer's UPI ID
     */
    public UpiPayment(String upiId) {
        super("UPI");
        this.upiId = upiId;
    }

    @Override
    protected void validate(double amount) throws PaymentFailedException {
        // A valid ID has letters, digits, dots or dashes, then "@", then the bank handle.
        if (upiId == null || !upiId.matches("[\\w.\\-]{2,}@[A-Za-z]{2,}")) {
            throw new PaymentFailedException("'" + upiId + "' is not a valid UPI ID (example: name@bank).");
        }
    }

    @Override
    public String getMaskedDetails() {
        return "UPI ID: " + upiId;
    }
}
