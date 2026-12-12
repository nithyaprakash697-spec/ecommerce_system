package com.ecommerce.cart;

import com.ecommerce.products.Product;

/**
 * One line in a shopping cart: a product and how many units of it are wanted.
 *
 * <p>This is a "has-a" relationship: a cart item <em>has a</em> product.</p>
 */
public class CartItem {

    private final Product product;
    private int quantity;

    /**
     * @param product  the product being bought
     * @param quantity number of units; must be greater than zero
     * @throws IllegalArgumentException if the quantity is not positive
     */
    public CartItem(Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    /**
     * @param quantity the new quantity; must be greater than zero
     * @throws IllegalArgumentException if the quantity is not positive
     */
    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        this.quantity = quantity;
    }

    /**
     * @return discounted price multiplied by quantity (before tax)
     */
    public double getLineTotal() {
        return product.getFinalPrice() * quantity;
    }

    /**
     * @return tax for this line, using the product's own tax rate
     */
    public double getLineTax() {
        return product.getTaxAmount() * quantity;
    }
}
