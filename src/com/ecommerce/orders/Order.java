package com.ecommerce.orders;

import com.ecommerce.cart.CartItem;
import com.ecommerce.cart.ShoppingCart;
import com.ecommerce.customers.Customer;
import com.ecommerce.payment.PaymentMethod;
import com.ecommerce.utils.DisplayHelper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A completed purchase.
 *
 * <p>An order takes a <em>snapshot</em> of the cart when it is created: the items and
 * every amount are copied, so later changes to the cart or to product prices never
 * alter an order that has already been placed.</p>
 */
public class Order {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    /** Shared counter that gives every order a unique ID: ORD1000, ORD1001, ... */
    private static int nextOrderNumber = 1000;

    private final String orderId;
    private final LocalDateTime orderDate;
    private final String customerId;
    private final String customerName;
    private final String deliveryAddress;
    private final List<CartItem> items = new ArrayList<>();
    private final double subtotal;
    private final double taxAmount;
    private final double shippingFee;
    private final double totalAmount;
    private final String paymentMethodName;
    private final String paymentDetails;
    private final String transactionId;
    private OrderStatus status;

    /**
     * Builds an order from a customer's cart after payment succeeded.
     *
     * @param customer      who is buying
     * @param cart          the cart being purchased (copied, not kept)
     * @param paymentMethod how the customer paid
     * @param transactionId the ID returned by the payment
     */
    public Order(Customer customer, ShoppingCart cart, PaymentMethod paymentMethod, String transactionId) {
        this.orderId = "ORD" + (nextOrderNumber++);
        this.orderDate = LocalDateTime.now();
        this.customerId = customer.getCustomerId();
        this.customerName = customer.getName();
        this.deliveryAddress = customer.getAddress();
        for (CartItem cartItem : cart.getItems()) {
            items.add(new CartItem(cartItem.getProduct(), cartItem.getQuantity()));
        }
        this.subtotal = cart.getSubtotal();
        this.taxAmount = cart.getTotalTax();
        this.shippingFee = cart.getShippingFee();
        this.totalAmount = cart.getGrandTotal();
        this.paymentMethodName = paymentMethod.getMethodName();
        this.paymentDetails = paymentMethod.getMaskedDetails();
        this.transactionId = transactionId;
        this.status = OrderStatus.CONFIRMED;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    /**
     * @return a read-only list of the purchased items
     */
    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Moves the order to a new stage.
     *
     * @param newStatus the stage to move to
     */
    public void setStatus(OrderStatus newStatus) {
        this.status = newStatus;
    }

    /**
     * @return one table row summarising the order
     */
    public String getSummaryLine() {
        return String.format("%-8s %-18s %6d %14s  %-10s", orderId, orderDate.format(DATE_FORMAT),
                countUnits(), DisplayHelper.formatMoney(totalAmount), status.getLabel());
    }

    /** Prints the complete invoice for this order. */
    public void displayOrder() {
        DisplayHelper.printHeader("ORDER DETAILS");
        System.out.println("Order ID:       " + orderId);
        System.out.println("Order Date:     " + orderDate.format(DATE_FORMAT));
        System.out.println("Customer:       " + customerName + " (" + customerId + ")");
        System.out.println("Deliver to:     " + deliveryAddress);
        System.out.println("Payment:        " + paymentMethodName + " - " + paymentDetails);
        System.out.println("Transaction ID: " + transactionId);
        System.out.println("Status:         " + status.getLabel());
        System.out.println();
        System.out.printf("%-6s %-24s %12s %5s %14s%n", "ID", "Name", "Unit Price", "Qty", "Line Total");
        DisplayHelper.printDivider();
        for (CartItem item : items) {
            System.out.printf("%-6s %-24s %12s %5d %14s%n",
                    item.getProduct().getId(),
                    DisplayHelper.truncate(item.getProduct().getName(), 24),
                    DisplayHelper.formatMoney(item.getProduct().getFinalPrice()),
                    item.getQuantity(),
                    DisplayHelper.formatMoney(item.getLineTotal()));
        }
        DisplayHelper.printDivider();
        System.out.printf("%-30s %s%n", "Subtotal (after discounts):", DisplayHelper.formatMoney(subtotal));
        System.out.printf("%-30s %s%n", "Tax (GST):", DisplayHelper.formatMoney(taxAmount));
        System.out.printf("%-30s %s%n", "Shipping:", shippingFee == 0 ? "FREE" : DisplayHelper.formatMoney(shippingFee));
        System.out.printf("%-30s %s%n", "FINAL AMOUNT:", DisplayHelper.formatMoney(totalAmount));
    }

    private int countUnits() {
        int units = 0;
        for (CartItem item : items) {
            units += item.getQuantity();
        }
        return units;
    }
}
