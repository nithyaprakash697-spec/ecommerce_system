package com.ecommerce.products;

/**
 * An electronic item such as a phone or laptop.
 *
 * <p>Adds a brand and warranty period, gives a 10% discount and is charged 18% GST.
 * (Rates are simplified for this learning project.)</p>
 */
public class ElectronicsProduct extends Product {

    private static final double DISCOUNT_RATE = 0.10;
    private static final double TAX_RATE = 0.18;

    private final String brand;
    private final int warrantyMonths;

    /**
     * @param id             unique product code
     * @param name           display name
     * @param price          price before discount
     * @param description    short description
     * @param stockQuantity  units available
     * @param brand          manufacturer name
     * @param warrantyMonths warranty length in months; must not be negative
     */
    public ElectronicsProduct(String id, String name, double price, String description,
                              int stockQuantity, String brand, int warrantyMonths) {
        super(id, name, price, description, stockQuantity);
        if (warrantyMonths < 0) {
            throw new IllegalArgumentException("Warranty months cannot be negative.");
        }
        this.brand = brand;
        this.warrantyMonths = warrantyMonths;
    }

    /** Electronics receive a 10% discount. */
    @Override
    public double calculateDiscount() {
        return roundToTwoDecimals(getPrice() * DISCOUNT_RATE);
    }

    @Override
    public double getTaxRate() {
        return TAX_RATE;
    }

    @Override
    public String getCategoryName() {
        return "Electronics";
    }

    @Override
    protected void displayCategoryDetails() {
        System.out.println("Brand: " + brand);
        System.out.println("Warranty: " + warrantyMonths + " months");
    }

    public String getBrand() {
        return brand;
    }

    public int getWarrantyMonths() {
        return warrantyMonths;
    }
}
