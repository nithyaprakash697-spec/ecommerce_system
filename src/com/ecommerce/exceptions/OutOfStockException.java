package com.ecommerce.exceptions;

/**
 * Thrown when a customer asks for more units of a product than are in stock.
 */
public class OutOfStockException extends EcommerceException {

    private static final long serialVersionUID = 1L;

    /**
     * @param productName       name of the product that is short on stock
     * @param requestedQuantity how many units were requested
     * @param availableQuantity how many units are actually available
     */
    public OutOfStockException(String productName, int requestedQuantity, int availableQuantity) {
        super("Not enough stock for '" + productName + "'. Requested: "
                + requestedQuantity + ", available: " + availableQuantity + ".");
    }
}
