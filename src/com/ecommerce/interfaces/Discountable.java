package com.ecommerce.interfaces;

/**
 * Behaviour contract for anything that can offer a discount.
 *
 * <p>Each product category decides its own discount rule, which is what makes
 * discount calculation a good example of runtime polymorphism.</p>
 */
public interface Discountable {

    /**
     * Calculates the discount amount (in currency, not percent) for one unit.
     *
     * @return the discount amount, rounded to two decimal places
     */
    double calculateDiscount();
}
