package com.ecommerce.orders;

/**
 * The stages an order moves through, in order.
 */
public enum OrderStatus {

    CONFIRMED("Confirmed"),
    SHIPPED("Shipped"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * @return {@code true} only while the order has not shipped yet
     */
    public boolean canBeCancelled() {
        return this == CONFIRMED;
    }

    /**
     * @return the next stage in the normal flow; DELIVERED and CANCELLED are final
     */
    public OrderStatus next() {
        switch (this) {
            case CONFIRMED:
                return SHIPPED;
            case SHIPPED:
                return DELIVERED;
            default:
                return this;
        }
    }
}
