package com.ecommerce.exceptions;

/**
 * Base class for every business-rule error in the E-commerce System.
 *
 * <p>Having one common parent lets callers catch all store-related problems
 * with a single {@code catch (EcommerceException e)} block, or catch a more
 * specific child (for example {@link OutOfStockException}) when they need to
 * react differently.</p>
 */
public class EcommerceException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a human-readable explanation.
     *
     * @param message the reason the operation failed
     */
    public EcommerceException(String message) {
        super(message);
    }
}
