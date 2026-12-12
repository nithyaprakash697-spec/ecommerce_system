package com.ecommerce.products;

/**
 * A clothing item such as a T-shirt or jeans.
 *
 * <p>Adds size, color and material, gives a 15% discount and is charged 12% GST.
 * (Rates are simplified for this learning project.)</p>
 */
public class ClothingProduct extends Product {

    private static final double DISCOUNT_RATE = 0.15;
    private static final double TAX_RATE = 0.12;

    private final String size;
    private final String color;
    private final String material;

    /**
     * @param id            unique product code
     * @param name          display name
     * @param price         price before discount
     * @param description   short description
     * @param stockQuantity units available
     * @param size          size label such as "M" or "32"
     * @param color         main color
     * @param material      fabric, for example "Cotton"
     */
    public ClothingProduct(String id, String name, double price, String description,
                           int stockQuantity, String size, String color, String material) {
        super(id, name, price, description, stockQuantity);
        this.size = size;
        this.color = color;
        this.material = material;
    }

    /** Clothing receives a 15% discount. */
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
        return "Clothing";
    }

    @Override
    protected void displayCategoryDetails() {
        System.out.println("Size: " + size);
        System.out.println("Color: " + color);
        System.out.println("Material: " + material);
    }

    public String getSize() {
        return size;
    }

    public String getColor() {
        return color;
    }

    public String getMaterial() {
        return material;
    }
}
