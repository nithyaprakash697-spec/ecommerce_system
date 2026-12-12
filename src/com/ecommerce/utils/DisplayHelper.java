package com.ecommerce.utils;

/**
 * Small helpers that keep console formatting consistent across the program.
 */
public final class DisplayHelper {

    private DisplayHelper() {
        // Utility class: no instances allowed.
    }

    /**
     * Formats an amount with the currency symbol and two decimal places.
     *
     * @param amount the amount to format
     * @return text such as {@code "₹1200.00"}
     */
    public static String formatMoney(double amount) {
        return String.format("%s%.2f", AppConstants.CURRENCY_SYMBOL, amount);
    }

    /**
     * Prints a title surrounded by equals signs, preceded by a blank line.
     *
     * @param title the heading text
     */
    public static void printHeader(String title) {
        System.out.println("\n=== " + title + " ===");
    }

    /** Prints a horizontal divider line. */
    public static void printDivider() {
        System.out.println("-".repeat(AppConstants.LINE_WIDTH));
    }

    /**
     * Shortens text so it fits inside a table column.
     *
     * @param text      the original text
     * @param maxLength the longest allowed result
     * @return the original text, or a shortened copy ending in "..."
     */
    public static String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }
}
