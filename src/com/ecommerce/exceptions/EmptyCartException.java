package com.ecommerce.exceptions;

/**
 * Thrown when a customer tries to check out with an empty shopping cart.
 */
public class EmptyCartException extends EcommerceException {

    private static final long serialVersionUID = 1L;

    public EmptyCartException() {
        super("Your cart is empty. Add at least one product before checkout.");
    }
}
