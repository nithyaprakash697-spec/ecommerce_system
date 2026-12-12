package com.ecommerce.orders;

import com.ecommerce.cart.CartItem;
import com.ecommerce.cart.ShoppingCart;
import com.ecommerce.customers.Customer;
import com.ecommerce.exceptions.EmptyCartException;
import com.ecommerce.exceptions.OutOfStockException;
import com.ecommerce.exceptions.PaymentFailedException;
import com.ecommerce.payment.PaymentMethod;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Turns carts into orders and keeps the order history.
 */
public class OrderManager {

    private final List<Order> orders = new ArrayList<>();

    /**
     * Checks out a customer's cart.
     *
     * @param customer      the buyer; their cart is purchased and then emptied
     * @param paymentMethod how they want to pay
     * @return the newly created order
     * @throws EmptyCartException     if the cart has nothing in it
     * @throws OutOfStockException    if stock ran out since the items were added
     * @throws PaymentFailedException if the payment is refused
     */
    public Order placeOrder(Customer customer, PaymentMethod paymentMethod)
            throws EmptyCartException, OutOfStockException, PaymentFailedException {
        ShoppingCart cart = customer.getCart();

        // Step 1: there must be something to buy.
        if (cart.isEmpty()) {
            throw new EmptyCartException();
        }

        // Step 2: re-check stock, because it may have changed since the item was added.
        for (CartItem item : cart.getItems()) {
            if (!item.getProduct().hasEnoughStock(item.getQuantity())) {
                throw new OutOfStockException(item.getProduct().getName(), item.getQuantity(),
                        item.getProduct().getStockQuantity());
            }
        }

        // Step 3: take the payment. If it fails, an exception stops everything here
        // and nothing below happens (no order, no stock change).
        String transactionId = paymentMethod.pay(cart.getGrandTotal());

        // Step 4: create the order. It copies the cart's items and totals.
        Order order = new Order(customer, cart, paymentMethod, transactionId);

        // Step 5: take the purchased units out of stock.
        for (CartItem item : cart.getItems()) {
            item.getProduct().reduceStock(item.getQuantity());
        }

        // Step 6: save the order and empty the cart.
        orders.add(order);
        cart.clear();
        return order;
    }

    /**
     * Cancels an order that has not shipped and returns its items to stock.
     *
     * @param order the order to cancel
     * @return {@code true} if cancelled, {@code false} if it is too late
     */
    public boolean cancelOrder(Order order) {
        if (!order.getStatus().canBeCancelled()) {
            return false;
        }
        for (CartItem item : order.getItems()) {
            item.getProduct().increaseStock(item.getQuantity());
        }
        order.setStatus(OrderStatus.CANCELLED);
        return true;
    }

    /**
     * Moves an order to its next stage (used to demonstrate order tracking).
     *
     * @param order the order to advance
     */
    public void advanceStatus(Order order) {
        order.setStatus(order.getStatus().next());
    }

    /**
     * @param orderId    the order ID, for example "ORD1000"
     * @param customerId the customer who must own the order
     * @return the order, or empty if it does not exist or belongs to someone else
     */
    public Optional<Order> findOrderForCustomer(String orderId, String customerId) {
        for (Order order : orders) {
            if (order.getOrderId().equalsIgnoreCase(orderId.trim())
                    && order.getCustomerId().equals(customerId)) {
                return Optional.of(order);
            }
        }
        return Optional.empty();
    }

    /**
     * @param customerId the customer whose orders are wanted
     * @return that customer's orders, oldest first
     */
    public List<Order> getOrdersForCustomer(String customerId) {
        List<Order> customerOrders = new ArrayList<>();
        for (Order order : orders) {
            if (order.getCustomerId().equals(customerId)) {
                customerOrders.add(order);
            }
        }
        return customerOrders;
    }
}
