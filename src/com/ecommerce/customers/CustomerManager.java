package com.ecommerce.customers;

import com.ecommerce.exceptions.InvalidDataException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Registers customers and finds them again by e-mail or ID.
 */
public class CustomerManager {

    private final List<Customer> customers = new ArrayList<>();

    /**
     * Creates and stores a new customer.
     *
     * @param name    full name
     * @param email   unique e-mail address
     * @param phone   10-digit phone number
     * @param address delivery address
     * @return the newly registered customer
     * @throws InvalidDataException if a field is invalid or the e-mail is already registered
     */
    public Customer registerCustomer(String name, String email, String phone, String address)
            throws InvalidDataException {
        Customer newCustomer = new Customer(name, email, phone, address);
        if (findByEmail(newCustomer.getEmail()).isPresent()) {
            throw new InvalidDataException("A customer with e-mail '" + newCustomer.getEmail()
                    + "' is already registered.");
        }
        customers.add(newCustomer);
        return newCustomer;
    }

    /**
     * @param email e-mail address (case-insensitive)
     * @return the customer, or empty if nobody has this e-mail
     */
    public Optional<Customer> findByEmail(String email) {
        for (Customer customer : customers) {
            if (customer.getEmail().equalsIgnoreCase(email.trim())) {
                return Optional.of(customer);
            }
        }
        return Optional.empty();
    }

    /**
     * @param customerId the customer ID, for example "CUST101"
     * @return the customer, or empty if the ID is unknown
     */
    public Optional<Customer> findById(String customerId) {
        for (Customer customer : customers) {
            if (customer.getCustomerId().equalsIgnoreCase(customerId.trim())) {
                return Optional.of(customer);
            }
        }
        return Optional.empty();
    }

    /**
     * @return a read-only list of all customers
     */
    public List<Customer> getAllCustomers() {
        return Collections.unmodifiableList(customers);
    }
}
