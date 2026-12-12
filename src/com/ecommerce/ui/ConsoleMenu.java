package com.ecommerce.ui;

import com.ecommerce.cart.CartItem;
import com.ecommerce.cart.ShoppingCart;
import com.ecommerce.customers.Customer;
import com.ecommerce.customers.CustomerManager;
import com.ecommerce.exceptions.EcommerceException;
import com.ecommerce.exceptions.InvalidDataException;
import com.ecommerce.exceptions.ProductNotFoundException;
import com.ecommerce.orders.Order;
import com.ecommerce.orders.OrderManager;
import com.ecommerce.payment.CardPayment;
import com.ecommerce.payment.CashOnDelivery;
import com.ecommerce.payment.PaymentMethod;
import com.ecommerce.payment.UpiPayment;
import com.ecommerce.products.Product;
import com.ecommerce.products.ProductCatalog;
import com.ecommerce.utils.AppConstants;
import com.ecommerce.utils.DisplayHelper;
import com.ecommerce.utils.InputReader;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * The text menu that connects the user to the store.
 *
 * <p>This class only handles <em>talking to the user</em>: printing menus and reading
 * choices. All real work (stock checks, totals, payments) is delegated to the
 * classes in the other packages, so the business rules can be changed or tested
 * without touching the menu.</p>
 */
public class ConsoleMenu {

    private final ProductCatalog catalog;
    private final CustomerManager customerManager;
    private final OrderManager orderManager;
    private final InputReader input;

    /** The logged-in customer, or {@code null} while nobody is logged in. */
    private Customer currentCustomer;

    /**
     * @param catalog         the products on sale
     * @param customerManager registered customers
     * @param orderManager    order history and checkout
     * @param input           keyboard reader
     */
    public ConsoleMenu(ProductCatalog catalog, CustomerManager customerManager,
                       OrderManager orderManager, InputReader input) {
        this.catalog = catalog;
        this.customerManager = customerManager;
        this.orderManager = orderManager;
        this.input = input;
    }

    /** Runs the program until the user chooses to exit or the input ends. */
    public void start() {
        DisplayHelper.printHeader("E-COMMERCE SYSTEM");
        try {
            boolean isRunning = true;
            while (isRunning) {
                isRunning = (currentCustomer == null) ? showWelcomeMenu() : showMainMenu();
            }
        } catch (NoSuchElementException inputEnded) {
            System.out.println("\nInput closed.");
        }
        System.out.println("Thank you for visiting. Goodbye!");
    }

    // ==================================================================
    // Welcome menu (nobody logged in)
    // ==================================================================

    private boolean showWelcomeMenu() {
        System.out.println("\n--- WELCOME ---");
        System.out.println("1. Login (existing customer)");
        System.out.println("2. Register (new customer)");
        System.out.println("0. Exit");
        int choice = input.readInt("Enter your choice: ", 0, 2);

        switch (choice) {
            case 1:
                handleLogin();
                return true;
            case 2:
                handleRegistration();
                return true;
            default:
                return false;
        }
    }

    private void handleLogin() {
        String email = input.readNonEmptyLine("Enter your registered e-mail: ");
        Optional<Customer> customer = customerManager.findByEmail(email);
        if (customer.isPresent()) {
            currentCustomer = customer.get();
            System.out.println("Welcome back, " + currentCustomer.getName() + "!");
        } else {
            System.out.println("No customer found with that e-mail. Please register first.");
        }
    }

    private void handleRegistration() {
        DisplayHelper.printHeader("NEW CUSTOMER REGISTRATION");
        String name = input.readNonEmptyLine("Full name: ");
        String email = input.readNonEmptyLine("E-mail: ");
        String phone = input.readNonEmptyLine("Phone (10 digits): ");
        String address = input.readNonEmptyLine("Delivery address: ");
        try {
            currentCustomer = customerManager.registerCustomer(name, email, phone, address);
            System.out.println("Registration successful! Your customer ID is "
                    + currentCustomer.getCustomerId() + ".");
        } catch (InvalidDataException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    // ==================================================================
    // Main menu (customer logged in)
    // ==================================================================

    private boolean showMainMenu() {
        System.out.println("\n=== MAIN MENU (" + currentCustomer.getName() + ") ===");
        System.out.println("1. Browse products");
        System.out.println("2. Search products");
        System.out.println("3. Add to cart");
        System.out.println("4. View cart");
        System.out.println("5. Update / remove cart items");
        System.out.println("6. Wishlist");
        System.out.println("7. Checkout");
        System.out.println("8. My orders");
        System.out.println("9. My profile");
        System.out.println("10. Logout");
        System.out.println("0. Exit");
        int choice = input.readInt("Enter your choice: ", 0, 10);

        switch (choice) {
            case 1:
                handleBrowseProducts();
                break;
            case 2:
                handleSearchProducts();
                break;
            case 3:
                handleAddToCart();
                break;
            case 4:
                currentCustomer.getCart().displayCart();
                break;
            case 5:
                handleUpdateCart();
                break;
            case 6:
                handleWishlist();
                break;
            case 7:
                handleCheckout();
                break;
            case 8:
                handleMyOrders();
                break;
            case 9:
                currentCustomer.displayProfile();
                break;
            case 10:
                System.out.println("Logged out. See you soon, " + currentCustomer.getName() + "!");
                currentCustomer = null;
                break;
            default:
                return false;
        }
        return true;
    }

    // ==================================================================
    // Browsing and searching
    // ==================================================================

    private void handleBrowseProducts() {
        List<String> categories = catalog.getCategoryNames();
        System.out.println("\nCategories:");
        for (int i = 0; i < categories.size(); i++) {
            System.out.println((i + 1) + ". " + categories.get(i));
        }
        int allOption = categories.size() + 1;
        System.out.println(allOption + ". All products");

        int choice = input.readInt("Choose a category: ", 1, allOption);
        List<Product> products = (choice == allOption)
                ? catalog.getAllProducts()
                : catalog.getProductsByCategory(categories.get(choice - 1));

        printProductTable(products);
        offerProductDetails();
    }

    private void handleSearchProducts() {
        String keyword = input.readNonEmptyLine("Enter a word from the product name: ");
        List<Product> matches = catalog.searchByName(keyword);
        if (matches.isEmpty()) {
            System.out.println("No products match '" + keyword + "'.");
            return;
        }
        printProductTable(matches);
        offerProductDetails();
    }

    private void printProductTable(List<Product> products) {
        DisplayHelper.printHeader("AVAILABLE PRODUCTS");
        System.out.printf("%-6s %-24s %-12s %11s %10s %11s %6s%n",
                "ID", "Name", "Category", "Price", "Discount", "Final", "Stock");
        DisplayHelper.printDivider();
        for (Product product : products) {
            System.out.printf("%-6s %-24s %-12s %11s %10s %11s %6d%n",
                    product.getId(),
                    DisplayHelper.truncate(product.getName(), 24),
                    product.getCategoryName(),
                    DisplayHelper.formatMoney(product.getPrice()),
                    DisplayHelper.formatMoney(product.calculateDiscount()),
                    DisplayHelper.formatMoney(product.getFinalPrice()),
                    product.getStockQuantity());
        }
    }

    private void offerProductDetails() {
        String productId = input.readLine("Enter a product ID for full details (or press Enter to go back): ");
        if (productId.isEmpty()) {
            return;
        }
        try {
            // displayInfo() runs the subclass version of the details automatically.
            catalog.findById(productId).displayInfo();
        } catch (ProductNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    // ==================================================================
    // Cart
    // ==================================================================

    private void handleAddToCart() {
        String productId = input.readNonEmptyLine("Enter Product ID to add: ");
        try {
            Product product = catalog.findById(productId);
            int quantity = input.readInt("Enter quantity (1-" + AppConstants.MAX_QUANTITY_PER_ADD + "): ",
                    1, AppConstants.MAX_QUANTITY_PER_ADD);
            currentCustomer.getCart().addItem(product, quantity);
            System.out.println("Added " + quantity + " x " + product.getName() + " to your cart.");
        } catch (EcommerceException e) {
            System.out.println("Could not add to cart: " + e.getMessage());
        }
    }

    private void handleUpdateCart() {
        ShoppingCart cart = currentCustomer.getCart();
        if (cart.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }
        cart.displayCart();
        System.out.println("\n1. Change quantity");
        System.out.println("2. Remove an item");
        System.out.println("3. Clear the cart");
        System.out.println("0. Back");
        int choice = input.readInt("Enter your choice: ", 0, 3);

        try {
            switch (choice) {
                case 1:
                    String productId = input.readNonEmptyLine("Product ID to change: ");
                    int newQuantity = input.readInt("New quantity (0 removes the item): ",
                            0, AppConstants.MAX_QUANTITY_PER_ADD);
                    cart.updateQuantity(productId, newQuantity);
                    System.out.println("Cart updated.");
                    break;
                case 2:
                    String idToRemove = input.readNonEmptyLine("Product ID to remove: ");
                    System.out.println(cart.removeItem(idToRemove)
                            ? "Item removed." : "That product is not in your cart.");
                    break;
                case 3:
                    cart.clear();
                    System.out.println("Cart cleared.");
                    break;
                default:
                    break;
            }
        } catch (EcommerceException e) {
            System.out.println("Could not update cart: " + e.getMessage());
        }
    }

    // ==================================================================
    // Wishlist
    // ==================================================================

    private void handleWishlist() {
        boolean isInWishlistMenu = true;
        while (isInWishlistMenu) {
            currentCustomer.getWishlist().display();
            System.out.println("\n1. Add a product to wishlist");
            System.out.println("2. Remove a product from wishlist");
            System.out.println("3. Move a product to cart");
            System.out.println("0. Back");
            int choice = input.readInt("Enter your choice: ", 0, 3);

            try {
                switch (choice) {
                    case 1:
                        Product toAdd = catalog.findById(input.readNonEmptyLine("Product ID: "));
                        System.out.println(currentCustomer.getWishlist().add(toAdd)
                                ? toAdd.getName() + " saved to your wishlist."
                                : "That product is already on your wishlist.");
                        break;
                    case 2:
                        String idToRemove = input.readNonEmptyLine("Product ID: ");
                        System.out.println(currentCustomer.getWishlist().remove(idToRemove)
                                ? "Removed from wishlist." : "That product is not on your wishlist.");
                        break;
                    case 3:
                        moveWishlistItemToCart();
                        break;
                    default:
                        isInWishlistMenu = false;
                        break;
                }
            } catch (EcommerceException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void moveWishlistItemToCart() throws EcommerceException {
        String productId = input.readNonEmptyLine("Product ID to move: ");
        if (!currentCustomer.getWishlist().contains(productId)) {
            System.out.println("That product is not on your wishlist.");
            return;
        }
        Product product = catalog.findById(productId);
        currentCustomer.getCart().addItem(product, 1);
        currentCustomer.getWishlist().remove(productId);
        System.out.println(product.getName() + " moved to your cart.");
    }

    // ==================================================================
    // Checkout
    // ==================================================================

    private void handleCheckout() {
        ShoppingCart cart = currentCustomer.getCart();
        if (cart.isEmpty()) {
            System.out.println("Your cart is empty. Add products before checkout.");
            return;
        }
        cart.displayCart();

        PaymentMethod paymentMethod = choosePaymentMethod();
        if (paymentMethod == null) {
            System.out.println("Checkout cancelled.");
            return;
        }

        String answer = input.readLine("Pay " + DisplayHelper.formatMoney(cart.getGrandTotal())
                + " using " + paymentMethod.getMethodName() + "? (y/n): ");
        if (!answer.equalsIgnoreCase("y")) {
            System.out.println("Checkout cancelled.");
            return;
        }

        try {
            Order order = orderManager.placeOrder(currentCustomer, paymentMethod);
            order.displayOrder();
            System.out.println("\nORDER CONFIRMED! Thank you for your order.");
        } catch (EcommerceException e) {
            System.out.println("Checkout could not be completed. " + e.getMessage());
        }
    }

    /**
     * Asks how the customer wants to pay.
     *
     * @return the chosen payment method, or {@code null} if the customer backs out
     */
    private PaymentMethod choosePaymentMethod() {
        System.out.println("\nPayment options:");
        System.out.println("1. UPI");
        System.out.println("2. Credit / Debit card");
        System.out.println("3. Cash on Delivery");
        System.out.println("0. Cancel");
        int choice = input.readInt("Enter your choice: ", 0, 3);

        switch (choice) {
            case 1:
                return new UpiPayment(input.readNonEmptyLine("Enter UPI ID (example: name@bank): "));
            case 2:
                String cardNumber = input.readNonEmptyLine("Enter 16-digit card number: ");
                String holderName = input.readNonEmptyLine("Enter card holder name: ");
                return new CardPayment(cardNumber, holderName);
            case 3:
                return new CashOnDelivery();
            default:
                return null;
        }
    }

    // ==================================================================
    // Orders
    // ==================================================================

    private void handleMyOrders() {
        List<Order> orders = orderManager.getOrdersForCustomer(currentCustomer.getCustomerId());
        if (orders.isEmpty()) {
            System.out.println("You have not placed any orders yet.");
            return;
        }

        DisplayHelper.printHeader("MY ORDERS");
        System.out.printf("%-8s %-18s %6s %14s  %-10s%n", "Order", "Date", "Units", "Total", "Status");
        DisplayHelper.printDivider();
        for (Order order : orders) {
            System.out.println(order.getSummaryLine());
        }

        System.out.println("\n1. View order details");
        System.out.println("2. Cancel an order");
        System.out.println("3. Advance order status (demo of order tracking)");
        System.out.println("0. Back");
        int choice = input.readInt("Enter your choice: ", 0, 3);
        if (choice == 0) {
            return;
        }

        String orderId = input.readNonEmptyLine("Enter Order ID: ");
        Optional<Order> found = orderManager.findOrderForCustomer(orderId, currentCustomer.getCustomerId());
        if (!found.isPresent()) {
            System.out.println("No order '" + orderId + "' found on your account.");
            return;
        }

        Order order = found.get();
        switch (choice) {
            case 1:
                order.displayOrder();
                break;
            case 2:
                System.out.println(orderManager.cancelOrder(order)
                        ? "Order " + order.getOrderId() + " cancelled. Items returned to stock; refund of "
                        + DisplayHelper.formatMoney(order.getTotalAmount()) + " will be processed."
                        : "This order can no longer be cancelled (status: " + order.getStatus().getLabel() + ").");
                break;
            default:
                orderManager.advanceStatus(order);
                System.out.println("Order " + order.getOrderId() + " is now: " + order.getStatus().getLabel());
                break;
        }
    }
}
