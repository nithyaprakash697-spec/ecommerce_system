package com.ecommerce.products;

import com.ecommerce.exceptions.InvalidDataException;
import com.ecommerce.exceptions.ProductNotFoundException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Holds every product the store sells and answers lookup questions.
 *
 * <p>Products are kept in a {@code LinkedHashMap} keyed by upper-case ID, so
 * lookups are fast and the original catalog order is preserved.</p>
 *
 * <p>The catalog only stores {@code Product} references. It never checks which
 * subclass an object is, which is polymorphism in action.</p>
 */
public class ProductCatalog {

    private final Map<String, Product> productsById = new LinkedHashMap<>();

    /**
     * Adds a product to the catalog.
     *
     * @param product the product to add
     * @throws InvalidDataException if a product with the same ID already exists
     */
    public void addProduct(Product product) throws InvalidDataException {
        if (productsById.containsKey(product.getId())) {
            throw new InvalidDataException("Duplicate product ID '" + product.getId() + "'.");
        }
        productsById.put(product.getId(), product);
    }

    /**
     * Finds a product by ID, ignoring upper/lower case.
     *
     * @param productId the ID to look for
     * @return the matching product
     * @throws ProductNotFoundException if no product has this ID
     */
    public Product findById(String productId) throws ProductNotFoundException {
        Product product = productsById.get(productId.trim().toUpperCase());
        if (product == null) {
            throw new ProductNotFoundException(productId);
        }
        return product;
    }

    /**
     * Finds products whose name contains the keyword (case-insensitive).
     *
     * @param keyword text to look for in product names
     * @return matching products, possibly empty
     */
    public List<Product> searchByName(String keyword) {
        String lowerKeyword = keyword.trim().toLowerCase();
        List<Product> matches = new ArrayList<>();
        for (Product product : productsById.values()) {
            if (product.getName().toLowerCase().contains(lowerKeyword)) {
                matches.add(product);
            }
        }
        return matches;
    }

    /**
     * @param categoryName a label such as "Electronics" (case-insensitive)
     * @return every product in that category, possibly empty
     */
    public List<Product> getProductsByCategory(String categoryName) {
        List<Product> matches = new ArrayList<>();
        for (Product product : productsById.values()) {
            if (product.getCategoryName().equalsIgnoreCase(categoryName)) {
                matches.add(product);
            }
        }
        return matches;
    }

    /**
     * @return the distinct category labels in catalog order
     */
    public List<String> getCategoryNames() {
        Set<String> categories = new LinkedHashSet<>();
        for (Product product : productsById.values()) {
            categories.add(product.getCategoryName());
        }
        return new ArrayList<>(categories);
    }

    /**
     * @return a read-only list of all products
     */
    public List<Product> getAllProducts() {
        return Collections.unmodifiableList(new ArrayList<>(productsById.values()));
    }

    /**
     * @return how many products are in the catalog
     */
    public int size() {
        return productsById.size();
    }
}
