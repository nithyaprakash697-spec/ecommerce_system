package com.ecommerce.customers;

import com.ecommerce.cart.ShoppingCart;
import com.ecommerce.exceptions.InvalidDataException;

/**
 * A registered shopper.
 *
 * <p>A customer <em>has a</em> shopping cart and <em>has a</em> wishlist (composition):
 * both are created together with the customer and belong to them alone.</p>
 */
public class Customer {

    /** Shared counter used to hand out customer IDs: CUST101, CUST102, ... */
    private static int nextCustomerNumber = 101;

    private final String customerId;
    private final String name;
    private final String email;
    private final String phone;
    private final String address;
    private final ShoppingCart cart = new ShoppingCart();
    private final Wishlist wishlist = new Wishlist();

    /**
     * @param name    full name
     * @param email   e-mail address (used to log in); must contain "@" and a dot after it
     * @param phone   phone number, digits only, 10 digits
     * @param address delivery address
     * @throws InvalidDataException if any field is missing or badly formatted
     */
    public Customer(String name, String email, String phone, String address) throws InvalidDataException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDataException("Name cannot be empty.");
        }
        if (email == null || !email.matches("[\\w.+\\-]+@[\\w\\-]+(\\.[\\w\\-]+)+")) {
            throw new InvalidDataException("'" + email + "' is not a valid e-mail address.");
        }
        if (phone == null || !phone.matches("\\d{10}")) {
            throw new InvalidDataException("Phone number must be exactly 10 digits.");
        }
        if (address == null || address.trim().isEmpty()) {
            throw new InvalidDataException("Address cannot be empty.");
        }
        this.customerId = "CUST" + (nextCustomerNumber++);
        this.name = name.trim();
        this.email = email.trim().toLowerCase();
        this.phone = phone;
        this.address = address.trim();
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public ShoppingCart getCart() {
        return cart;
    }

    public Wishlist getWishlist() {
        return wishlist;
    }

    /** Prints the customer's profile. */
    public void displayProfile() {
        System.out.println("\nCustomer ID: " + customerId);
        System.out.println("Name: " + name);
        System.out.println("Email: " + email);
        System.out.println("Phone: " + phone);
        System.out.println("Address: " + address);
        System.out.println("Items in cart: " + cart.getTotalUnitCount());
        System.out.println("Wishlist items: " + wishlist.size());
    }
}
