package com.ecommerce.utils;

/**
 * Central place for the fixed values used across the application.
 *
 * <p>Keeping constants here (instead of scattering "magic numbers" through the
 * code) means a rule such as the shipping fee is changed in exactly one place.</p>
 */
public final class AppConstants {

    /** Currency symbol printed before every price. */
    public static final String CURRENCY_SYMBOL = "\u20B9"; // Indian Rupee sign

    /** Default location of the product catalog, relative to the project root. */
    public static final String DEFAULT_CATALOG_PATH = "data/products.csv";

    /** Width of divider lines in the console output. */
    public static final int LINE_WIDTH = 78;

    /** Largest quantity of a single product a customer may add in one step. */
    public static final int MAX_QUANTITY_PER_ADD = 20;

    /** Orders with a subtotal at or above this value ship for free. */
    public static final double FREE_SHIPPING_THRESHOLD = 1000.00;

    /** Shipping fee charged when the order is below the free-shipping threshold. */
    public static final double SHIPPING_FEE = 50.00;

    /** Highest order value allowed for Cash on Delivery. */
    public static final double CASH_ON_DELIVERY_LIMIT = 50000.00;

    private AppConstants() {
        // Utility class: no instances allowed.
    }
}
