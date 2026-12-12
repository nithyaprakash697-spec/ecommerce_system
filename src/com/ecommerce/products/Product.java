package com.ecommerce.products;

import com.ecommerce.exceptions.OutOfStockException;
import com.ecommerce.interfaces.Discountable;
import com.ecommerce.interfaces.Taxable;
import com.ecommerce.utils.DisplayHelper;

/**
 * Abstract parent of every item sold in the store.
 *
 * <p><b>Why abstract?</b> A generic "product" does not exist on its own: every real
 * item is Electronics, Clothing or a Book. The class therefore holds everything the
 * categories share (ID, name, price, stock) and leaves the category-specific
 * rules (discount, tax rate, extra details) to its subclasses.</p>
 *
 * <p><b>OOP concepts shown here:</b></p>
 * <ul>
 *   <li>Abstraction: {@link #calculateDiscount()}, {@link #getTaxRate()},
 *       {@link #getCategoryName()} and {@link #displayCategoryDetails()} have no body here.</li>
 *   <li>Encapsulation: all fields are private and reached through getters.</li>
 *   <li>Template Method: {@link #displayInfo()} fixes the display order and calls
 *       the subclass hook {@link #displayCategoryDetails()}.</li>
 *   <li>Interfaces: implements {@link Discountable} and {@link Taxable}.</li>
 *   <li>Static member: {@link #getTotalProductsCreated()} counts objects of all subclasses.</li>
 * </ul>
 */
public abstract class Product implements Discountable, Taxable {

    /** Shared by all products: how many Product objects have been created so far. */
    private static int totalProductsCreated = 0;

    private final String id;
    private final String name;
    private final String description;
    private double price;
    private int stockQuantity;

    /**
     * Sets up the attributes common to all products.
     *
     * @param id            unique product code, for example "E001"
     * @param name          display name
     * @param price         price before discount; must be greater than zero
     * @param description   short description
     * @param stockQuantity units available; must not be negative
     * @throws IllegalArgumentException if any value is invalid
     */
    protected Product(String id, String name, double price, String description, int stockQuantity) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero for product " + id + ".");
        }
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock cannot be negative for product " + id + ".");
        }
        this.id = id.trim().toUpperCase();
        this.name = name.trim();
        this.price = price;
        this.description = description == null ? "" : description.trim();
        this.stockQuantity = stockQuantity;
        totalProductsCreated++;
    }

    // ------------------------------------------------------------------
    // Abstract methods: every concrete category must provide these
    // ------------------------------------------------------------------

    /**
     * @return the category label, for example "Electronics"
     */
    public abstract String getCategoryName();

    /**
     * Prints the extra attributes that only this category has
     * (brand, size, author, and so on).
     */
    protected abstract void displayCategoryDetails();

    // ------------------------------------------------------------------
    // Concrete methods: shared behaviour inherited by every category
    // ------------------------------------------------------------------

    /**
     * @return price after the category discount is removed
     */
    public double getFinalPrice() {
        return roundToTwoDecimals(price - calculateDiscount());
    }

    /**
     * @return tax on one unit, charged on the discounted price
     */
    public double getTaxAmount() {
        return roundToTwoDecimals(calculateTax(getFinalPrice()));
    }

    /**
     * @param quantity the number of units wanted
     * @return {@code true} if the quantity is positive and not more than the stock
     */
    public boolean hasEnoughStock(int quantity) {
        return quantity > 0 && quantity <= stockQuantity;
    }

    /**
     * Removes units from stock after a sale.
     *
     * @param quantity units to remove
     * @throws OutOfStockException if there are fewer units than requested
     */
    public void reduceStock(int quantity) throws OutOfStockException {
        if (!hasEnoughStock(quantity)) {
            throw new OutOfStockException(name, quantity, stockQuantity);
        }
        stockQuantity -= quantity;
    }

    /**
     * Adds units back to stock, for example when an order is cancelled.
     *
     * @param quantity units to add; ignored if not positive
     */
    public void increaseStock(int quantity) {
        if (quantity > 0) {
            stockQuantity += quantity;
        }
    }

    /**
     * Prints the full product details. This is a <b>template method</b>:
     * the common lines are printed here, then the subclass adds its own lines.
     */
    public final void displayInfo() {
        System.out.println("\nID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Category: " + getCategoryName());
        System.out.println("Price: " + DisplayHelper.formatMoney(price));
        System.out.println("Description: " + description);
        System.out.println("Stock: " + stockQuantity);
        System.out.println("Discount: " + DisplayHelper.formatMoney(calculateDiscount()));
        System.out.println("Final Price: " + DisplayHelper.formatMoney(getFinalPrice()));
        System.out.println("Tax (" + Math.round(getTaxRate() * 100) + "%): "
                + DisplayHelper.formatMoney(getTaxAmount()));
        displayCategoryDetails();
        DisplayHelper.printDivider();
    }

    /**
     * Rounds a money value to two decimal places.
     *
     * @param value the raw value
     * @return the value rounded to paise
     */
    protected static double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    /**
     * @return how many Product objects (of any category) have been created
     */
    public static int getTotalProductsCreated() {
        return totalProductsCreated;
    }

    // ------------------------------------------------------------------
    // Getters and one setter
    // ------------------------------------------------------------------

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    /**
     * Changes the price after validating it.
     *
     * @param newPrice the new price, greater than zero
     * @throws IllegalArgumentException if the price is not positive
     */
    public void setPrice(double newPrice) {
        if (newPrice <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }
        this.price = newPrice;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + name + " (" + getCategoryName() + ") - "
                + DisplayHelper.formatMoney(getFinalPrice());
    }
}
