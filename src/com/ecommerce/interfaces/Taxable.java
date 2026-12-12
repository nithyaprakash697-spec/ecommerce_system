package com.ecommerce.interfaces;

/**
 * Behaviour contract for anything that is charged tax.
 *
 * <p>Besides the abstract {@link #getTaxRate()}, this interface shows a Java 8
 * <em>default method</em>: {@link #calculateTax(double)} is written once here and
 * is inherited automatically by every implementing class.</p>
 */
public interface Taxable {

    /**
     * @return the tax rate as a fraction, for example {@code 0.18} for 18% GST
     */
    double getTaxRate();

    /**
     * Calculates the tax on an amount using this object's tax rate.
     *
     * @param taxableAmount the amount on which tax is charged
     * @return the tax amount
     */
    default double calculateTax(double taxableAmount) {
        return taxableAmount * getTaxRate();
    }
}
