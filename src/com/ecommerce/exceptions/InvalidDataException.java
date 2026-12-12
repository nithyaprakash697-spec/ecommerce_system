package com.ecommerce.exceptions;

/**
 * Thrown when input data is invalid: a bad line in the product catalog file,
 * a malformed e-mail address, a duplicate customer, and similar problems.
 */
public class InvalidDataException extends EcommerceException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message description of what is wrong with the data
     */
    public InvalidDataException(String message) {
        super(message);
    }
}
