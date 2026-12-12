package com.ecommerce.exceptions;

/**
 * Thrown when a product ID is not present in the catalog or in the cart.
 */
public class ProductNotFoundException extends EcommerceException {

    private static final long serialVersionUID = 1L;

    /**
     * @param productId the ID that could not be found
     */
    public ProductNotFoundException(String productId) {
        super("No product found with ID '" + productId + "'.");
    }
}
