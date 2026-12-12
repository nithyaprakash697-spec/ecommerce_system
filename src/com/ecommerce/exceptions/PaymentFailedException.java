package com.ecommerce.exceptions;

/**
 * Thrown when a payment cannot be completed (invalid details, limit exceeded, etc.).
 */
public class PaymentFailedException extends EcommerceException {

    private static final long serialVersionUID = 1L;

    /**
     * @param reason a clear explanation shown to the customer
     */
    public PaymentFailedException(String reason) {
        super("Payment failed: " + reason);
    }
}
