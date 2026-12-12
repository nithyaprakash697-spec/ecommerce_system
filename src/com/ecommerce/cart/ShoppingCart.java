package com.ecommerce.cart;

import com.ecommerce.exceptions.OutOfStockException;
import com.ecommerce.exceptions.ProductNotFoundException;
import com.ecommerce.products.Product;
import com.ecommerce.utils.AppConstants;
import com.ecommerce.utils.DisplayHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A customer's basket of products.
 *
 * <p>Totals are calculated on demand from the items, instead of being stored in a
 * field. This avoids the classic bug where a stored total becomes out of date
 * after an item changes.</p>
 *
 * <p>The cart works with the {@code Product} type only. Whether an item is
 * Electronics, Clothing or a Book, the correct discount and tax are applied
 * automatically through polymorphism.</p>
 */
public class ShoppingCart {

    private final Map<String, CartItem> itemsByProductId = new LinkedHashMap<>();

    /**
     * Adds a product. If it is already in the cart, the quantities are combined.
     *
     * @param product  the product to add
     * @param quantity units to add; must be greater than zero
     * @throws OutOfStockException      if the combined quantity is more than the stock
     * @throws IllegalArgumentException if the quantity is not positive
     */
    public void addItem(Product product, int quantity) throws OutOfStockException {
        // Step 1: reject nonsense quantities early.
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        // Step 2: work out how many units the cart would hold after this add.
        CartItem existingItem = itemsByProductId.get(product.getId());
        int quantityAlreadyInCart = (existingItem == null) ? 0 : existingItem.getQuantity();
        int newTotalQuantity = quantityAlreadyInCart + quantity;

        // Step 3: make sure the store really has that many units.
        if (!product.hasEnoughStock(newTotalQuantity)) {
            throw new OutOfStockException(product.getName(), newTotalQuantity, product.getStockQuantity());
        }

        // Step 4: update the existing line or create a new one.
        if (existingItem == null) {
            itemsByProductId.put(product.getId(), new CartItem(product, quantity));
        } else {
            existingItem.setQuantity(newTotalQuantity);
        }
    }

    /**
     * Removes a product line from the cart.
     *
     * @param productId the ID of the product to remove
     * @return {@code true} if something was removed, {@code false} if it was not in the cart
     */
    public boolean removeItem(String productId) {
        return itemsByProductId.remove(productId.trim().toUpperCase()) != null;
    }

    /**
     * Sets the quantity of a product already in the cart. A quantity of zero removes it.
     *
     * @param productId   the product to change
     * @param newQuantity the new quantity (zero removes the line)
     * @throws ProductNotFoundException if the product is not in the cart
     * @throws OutOfStockException      if the store has fewer units than requested
     */
    public void updateQuantity(String productId, int newQuantity)
            throws ProductNotFoundException, OutOfStockException {
        CartItem item = itemsByProductId.get(productId.trim().toUpperCase());
        if (item == null) {
            throw new ProductNotFoundException(productId);
        }
        if (newQuantity == 0) {
            itemsByProductId.remove(item.getProduct().getId());
            return;
        }
        if (!item.getProduct().hasEnoughStock(newQuantity)) {
            throw new OutOfStockException(item.getProduct().getName(), newQuantity,
                    item.getProduct().getStockQuantity());
        }
        item.setQuantity(newQuantity);
    }

    /** Removes every item from the cart. */
    public void clear() {
        itemsByProductId.clear();
    }

    public boolean isEmpty() {
        return itemsByProductId.isEmpty();
    }

    /**
     * @return the total number of units across all lines
     */
    public int getTotalUnitCount() {
        int totalUnits = 0;
        for (CartItem item : itemsByProductId.values()) {
            totalUnits += item.getQuantity();
        }
        return totalUnits;
    }

    /**
     * @return a read-only snapshot of the cart lines
     */
    public List<CartItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(itemsByProductId.values()));
    }

    /**
     * @return sum of discounted line totals, before tax and shipping
     */
    public double getSubtotal() {
        double subtotal = 0;
        for (CartItem item : itemsByProductId.values()) {
            subtotal += item.getLineTotal();
        }
        return round(subtotal);
    }

    /**
     * @return total tax across all lines (each product uses its own tax rate)
     */
    public double getTotalTax() {
        double totalTax = 0;
        for (CartItem item : itemsByProductId.values()) {
            totalTax += item.getLineTax();
        }
        return round(totalTax);
    }

    /**
     * @return zero for an empty cart or a subtotal at or above the free-shipping limit,
     *         otherwise the standard shipping fee
     */
    public double getShippingFee() {
        if (isEmpty() || getSubtotal() >= AppConstants.FREE_SHIPPING_THRESHOLD) {
            return 0;
        }
        return AppConstants.SHIPPING_FEE;
    }

    /**
     * @return subtotal + tax + shipping: the amount the customer pays
     */
    public double getGrandTotal() {
        return round(getSubtotal() + getTotalTax() + getShippingFee());
    }

    /** Prints the cart as a table followed by the cost breakdown. */
    public void displayCart() {
        DisplayHelper.printHeader("SHOPPING CART");
        if (isEmpty()) {
            System.out.println("Your cart is empty!");
            return;
        }

        System.out.printf("%-6s %-24s %12s %5s %14s%n", "ID", "Name", "Unit Price", "Qty", "Line Total");
        DisplayHelper.printDivider();
        for (CartItem item : itemsByProductId.values()) {
            Product product = item.getProduct();
            System.out.printf("%-6s %-24s %12s %5d %14s%n",
                    product.getId(),
                    DisplayHelper.truncate(product.getName(), 24),
                    DisplayHelper.formatMoney(product.getFinalPrice()),
                    item.getQuantity(),
                    DisplayHelper.formatMoney(item.getLineTotal()));
        }
        DisplayHelper.printDivider();
        printCostBreakdown();
    }

    /** Prints subtotal, tax, shipping and the grand total. */
    public void printCostBreakdown() {
        System.out.printf("%-30s %s%n", "Subtotal (after discounts):", DisplayHelper.formatMoney(getSubtotal()));
        System.out.printf("%-30s %s%n", "Tax (GST):", DisplayHelper.formatMoney(getTotalTax()));
        System.out.printf("%-30s %s%n", "Shipping:",
                getShippingFee() == 0 ? "FREE" : DisplayHelper.formatMoney(getShippingFee()));
        System.out.printf("%-30s %s%n", "TOTAL TO PAY:", DisplayHelper.formatMoney(getGrandTotal()));
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
