package com.ecommerce.customers;

import com.ecommerce.products.Product;
import com.ecommerce.utils.DisplayHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Products a customer wants to remember for later. Duplicates are not allowed.
 */
public class Wishlist {

    private final List<Product> products = new ArrayList<>();

    /**
     * @param product the product to save
     * @return {@code true} if added, {@code false} if it was already on the list
     */
    public boolean add(Product product) {
        if (contains(product.getId())) {
            return false;
        }
        products.add(product);
        return true;
    }

    /**
     * @param productId the ID of the product to remove
     * @return {@code true} if something was removed
     */
    public boolean remove(String productId) {
        return products.removeIf(product -> product.getId().equalsIgnoreCase(productId.trim()));
    }

    public boolean contains(String productId) {
        for (Product product : products) {
            if (product.getId().equalsIgnoreCase(productId.trim())) {
                return true;
            }
        }
        return false;
    }

    public boolean isEmpty() {
        return products.isEmpty();
    }

    public int size() {
        return products.size();
    }

    /**
     * @return a read-only view of the saved products
     */
    public List<Product> getProducts() {
        return Collections.unmodifiableList(products);
    }

    /** Prints the wishlist as a short table. */
    public void display() {
        DisplayHelper.printHeader("WISHLIST");
        if (products.isEmpty()) {
            System.out.println("Your wishlist is empty.");
            return;
        }
        for (Product product : products) {
            System.out.printf("%-6s %-24s %-12s %12s%n", product.getId(),
                    DisplayHelper.truncate(product.getName(), 24), product.getCategoryName(),
                    DisplayHelper.formatMoney(product.getFinalPrice()));
        }
    }
}
