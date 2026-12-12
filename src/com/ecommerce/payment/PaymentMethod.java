package com.ecommerce.payment;

import com.ecommerce.exceptions.PaymentFailedException;

/**
 * Abstract parent of every way a customer can pay.
 *
 * <p>The public {@link #pay(double)} method is a <b>template method</b>: it fixes the
 * steps (check amount, run the method-specific validation, create a transaction ID)
 * and lets each subclass supply only its own validation rule.</p>
 */
public abstract class PaymentMethod {

    /** Shared counter that gives every successful payment a unique transaction ID. */
    private static int nextTransactionNumber = 5000;

    private final String methodName;

    /**
     * @param methodName a friendly label such as "UPI"
     */
    protected PaymentMethod(String methodName) {
        this.methodName = methodName;
    }

    /**
     * Method-specific check, for example "does the UPI ID look right?".
     *
     * @param amount the amount about to be charged
     * @throws PaymentFailedException with a clear reason if the payment must be refused
     */
    protected abstract void validate(double amount) throws PaymentFailedException;

    /**
     * @return payment details safe to print, for example a card number with only the last 4 digits
     */
    public abstract String getMaskedDetails();

    /**
     * Processes a payment.
     *
     * @param amount the amount to charge; must be greater than zero
     * @return a unique transaction ID such as "TXN5000"
     * @throws PaymentFailedException if the amount or the payment details are not acceptable
     */
    public final String pay(double amount) throws PaymentFailedException {
        // Step 1: the amount must make sense.
        if (amount <= 0) {
            throw new PaymentFailedException("amount must be greater than zero.");
        }
        // Step 2: let the subclass apply its own rule.
        validate(amount);
        // Step 3: the payment is accepted, so issue a transaction ID.
        return "TXN" + (nextTransactionNumber++);
    }

    public String getMethodName() {
        return methodName;
    }
}
