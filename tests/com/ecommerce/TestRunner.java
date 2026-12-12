package com.ecommerce;

import com.ecommerce.cart.ShoppingCart;
import com.ecommerce.customers.Customer;
import com.ecommerce.customers.CustomerManager;
import com.ecommerce.customers.Wishlist;
import com.ecommerce.exceptions.EmptyCartException;
import com.ecommerce.exceptions.InvalidDataException;
import com.ecommerce.exceptions.OutOfStockException;
import com.ecommerce.exceptions.PaymentFailedException;
import com.ecommerce.exceptions.ProductNotFoundException;
import com.ecommerce.orders.Order;
import com.ecommerce.orders.OrderManager;
import com.ecommerce.orders.OrderStatus;
import com.ecommerce.payment.CardPayment;
import com.ecommerce.payment.CashOnDelivery;
import com.ecommerce.payment.PaymentMethod;
import com.ecommerce.payment.UpiPayment;
import com.ecommerce.products.BookProduct;
import com.ecommerce.products.ClothingProduct;
import com.ecommerce.products.ElectronicsProduct;
import com.ecommerce.products.Product;
import com.ecommerce.products.ProductCatalog;
import com.ecommerce.products.ProductFactory;

import java.util.Arrays;
import java.util.List;

/**
 * A small self-made test runner (no external libraries needed).
 *
 * <p>Each test prints PASS or FAIL. Run it with:
 * {@code java -cp out com.ecommerce.TestRunner}</p>
 */
public class TestRunner {

    /** A piece of code that is expected to throw an exception. */
    private interface RiskyAction {
        void run() throws Exception;
    }

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        testProductPolymorphism();
        testProductValidationAndStock();
        testProductFactory();
        testCatalog();
        testShoppingCart();
        testPayments();
        testOrders();
        testCustomersAndWishlist();

        System.out.println("\n==============================");
        System.out.println("Tests passed: " + passed);
        System.out.println("Tests failed: " + failed);
        System.out.println("==============================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private static void check(String testName, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + testName);
        } else {
            failed++;
            System.out.println("FAIL  " + testName);
        }
    }

    private static void checkThrows(String testName, Class<? extends Exception> expected, RiskyAction action) {
        try {
            action.run();
            check(testName + " (expected " + expected.getSimpleName() + ")", false);
        } catch (Exception e) {
            check(testName, expected.isInstance(e));
        }
    }

    private static ElectronicsProduct phone() {
        return new ElectronicsProduct("E1", "Phone", 50000, "Test phone", 10, "Brand", 24);
    }

    private static ClothingProduct shirt() {
        return new ClothingProduct("C1", "Shirt", 1200, "Test shirt", 10, "M", "Blue", "Cotton");
    }

    private static BookProduct book() {
        return new BookProduct("B1", "Book", 800, "Test book", 10, "Author", "123", 400, "Fiction");
    }

    private static Customer newCustomer(String email) throws InvalidDataException {
        return new Customer("Test User", email, "9876543210", "Test Street");
    }

    // ------------------------------------------------------------------
    // Test groups
    // ------------------------------------------------------------------

    private static void testProductPolymorphism() {
        System.out.println("\n--- Inheritance and polymorphism ---");
        List<Product> products = Arrays.asList(phone(), shirt(), book());

        check("Electronics discount is 10%", phone().calculateDiscount() == 5000.00);
        check("Clothing discount is 15%", shirt().calculateDiscount() == 180.00);
        check("Book discount is 10%", book().calculateDiscount() == 80.00);
        check("Final price = price - discount (electronics)", phone().getFinalPrice() == 45000.00);
        check("Electronics tax is 18% of final price", phone().getTaxAmount() == 8100.00);
        check("Clothing tax is 12% of final price", shirt().getTaxAmount() == 122.40);
        check("Book tax is 5% of final price", book().getTaxAmount() == 36.00);

        // One loop, three different behaviours: runtime polymorphism.
        StringBuilder categories = new StringBuilder();
        for (Product product : products) {
            categories.append(product.getCategoryName()).append(';');
        }
        check("Same Product reference gives category-specific names",
                categories.toString().equals("Electronics;Clothing;Books;"));
        check("Subclass objects are Products (is-a)", products.get(0) instanceof Product);
    }

    private static void testProductValidationAndStock() throws Exception {
        System.out.println("\n--- Product validation and stock ---");
        checkThrows("Zero price is rejected", IllegalArgumentException.class,
                () -> new BookProduct("B9", "Bad", 0, "x", 1, "a", "i", 10, "g"));
        checkThrows("Negative stock is rejected", IllegalArgumentException.class,
                () -> new ClothingProduct("C9", "Bad", 100, "x", -1, "M", "Red", "Cotton"));
        checkThrows("Empty ID is rejected", IllegalArgumentException.class,
                () -> new ElectronicsProduct(" ", "Bad", 100, "x", 1, "b", 1));

        Product product = phone();
        product.reduceStock(3);
        check("reduceStock lowers stock", product.getStockQuantity() == 7);
        checkThrows("Cannot sell more than in stock", OutOfStockException.class, () -> product.reduceStock(8));
        product.increaseStock(2);
        check("increaseStock raises stock", product.getStockQuantity() == 9);

        int before = Product.getTotalProductsCreated();
        shirt();
        check("Static counter increases with each new product", Product.getTotalProductsCreated() == before + 1);
    }

    private static void testProductFactory() throws Exception {
        System.out.println("\n--- ProductFactory (CSV parsing) ---");
        check("Electronics line creates ElectronicsProduct",
                ProductFactory.createFromCsvLine("ELECTRONICS,E9,TV,20000,Smart TV,5,Brand,12")
                        instanceof ElectronicsProduct);
        check("Clothing line creates ClothingProduct",
                ProductFactory.createFromCsvLine("CLOTHING,C9,Cap,300,Cap,5,M,Red,Cotton")
                        instanceof ClothingProduct);
        check("Book line creates BookProduct",
                ProductFactory.createFromCsvLine("BOOK,B9,Novel,300,Novel,5,Author,111,200,Fiction")
                        instanceof BookProduct);
        check("Type is case-insensitive",
                ProductFactory.createFromCsvLine("book,B8,Novel,300,Novel,5,Author,111,200,Fiction")
                        instanceof BookProduct);
        checkThrows("Unknown type is rejected", InvalidDataException.class,
                () -> ProductFactory.createFromCsvLine("TOY,T1,Car,100,Toy,5"));
        checkThrows("Too few columns is rejected", InvalidDataException.class,
                () -> ProductFactory.createFromCsvLine("BOOK,B1,Name"));
        checkThrows("Bad number is rejected", InvalidDataException.class,
                () -> ProductFactory.createFromCsvLine("BOOK,B1,Name,abc,Desc,5,A,I,100,G"));
        checkThrows("Missing category columns is rejected", InvalidDataException.class,
                () -> ProductFactory.createFromCsvLine("ELECTRONICS,E1,TV,100,Desc,5,Brand"));
    }

    private static void testCatalog() throws Exception {
        System.out.println("\n--- ProductCatalog ---");
        ProductCatalog catalog = new ProductCatalog();
        catalog.addProduct(phone());
        catalog.addProduct(shirt());
        catalog.addProduct(book());

        check("findById ignores case", catalog.findById("e1").getName().equals("Phone"));
        checkThrows("Unknown ID throws ProductNotFoundException", ProductNotFoundException.class,
                () -> catalog.findById("NOPE"));
        checkThrows("Duplicate ID is rejected", InvalidDataException.class, () -> catalog.addProduct(phone()));
        check("Search finds by part of name", catalog.searchByName("shi").size() == 1);
        check("Search with no match returns empty list", catalog.searchByName("zzz").isEmpty());
        check("Category filter works", catalog.getProductsByCategory("books").size() == 1);
        check("Three distinct categories listed", catalog.getCategoryNames().size() == 3);
    }

    private static void testShoppingCart() throws Exception {
        System.out.println("\n--- ShoppingCart ---");
        ShoppingCart cart = new ShoppingCart();
        Product shirt = shirt();
        Product phone = phone();

        check("New cart is empty", cart.isEmpty());
        cart.addItem(shirt, 2);
        check("Adding an item makes the cart non-empty", !cart.isEmpty());
        cart.addItem(shirt, 3);
        check("Adding the same product merges quantities", cart.getTotalUnitCount() == 5
                && cart.getItems().size() == 1);
        checkThrows("Cannot add more than stock", OutOfStockException.class, () -> cart.addItem(shirt, 6));
        checkThrows("Quantity zero is rejected", IllegalArgumentException.class, () -> cart.addItem(shirt, 0));

        check("Subtotal uses discounted prices (5 x 1020)", cart.getSubtotal() == 5100.00);
        check("Tax uses the 12% clothing rate", cart.getTotalTax() == 612.00);
        check("Free shipping at or above threshold", cart.getShippingFee() == 0);

        cart.updateQuantity("C1", 1);
        check("Shipping is still free at subtotal 1020 (limit is 1000)", cart.getShippingFee() == 0);

        ShoppingCart smallCart = new ShoppingCart();
        smallCart.addItem(new BookProduct("B2", "Cheap Book", 500, "x", 5, "A", "1", 100, "G"), 1);
        check("Shipping fee applies below threshold (subtotal 450)", smallCart.getShippingFee() == 50.00);
        check("Grand total = subtotal + tax + shipping", smallCart.getGrandTotal() == 450.00 + 22.50 + 50.00);

        cart.addItem(phone, 1);
        check("Mixed categories: each uses its own tax rate", cart.getTotalTax() == 122.40 + 8100.00);
        checkThrows("Updating a missing product fails", ProductNotFoundException.class,
                () -> cart.updateQuantity("ZZZ", 1));
        cart.updateQuantity("C1", 0);
        check("Quantity 0 removes the line", cart.getItems().size() == 1);
        check("removeItem returns true when removed", cart.removeItem("e1"));
        check("removeItem returns false when absent", !cart.removeItem("e1"));
        check("Empty cart has zero shipping", cart.getShippingFee() == 0);
    }

    private static void testPayments() throws Exception {
        System.out.println("\n--- Payments ---");
        PaymentMethod upi = new UpiPayment("student@bank");
        String firstId = upi.pay(500);
        check("Valid UPI payment returns a transaction ID", firstId.startsWith("TXN"));
        check("Transaction IDs are unique", !firstId.equals(new UpiPayment("a.b@bank").pay(10)));
        checkThrows("Invalid UPI ID fails", PaymentFailedException.class, () -> new UpiPayment("nope").pay(100));
        checkThrows("Zero amount fails", PaymentFailedException.class, () -> upi.pay(0));

        PaymentMethod card = new CardPayment("1234 5678 9012 3456", "Test User");
        check("Valid card payment succeeds", card.pay(100).startsWith("TXN"));
        check("Card shows only the last 4 digits",
                card.getMaskedDetails().contains("3456") && !card.getMaskedDetails().contains("1234"));
        checkThrows("Short card number fails", PaymentFailedException.class,
                () -> new CardPayment("1234", "Test User").pay(100));
        checkThrows("Missing card holder fails", PaymentFailedException.class,
                () -> new CardPayment("1234567890123456", " ").pay(100));

        check("Cash on Delivery works below the limit", new CashOnDelivery().pay(1000).startsWith("TXN"));
        checkThrows("Cash on Delivery refused above the limit", PaymentFailedException.class,
                () -> new CashOnDelivery().pay(50000.01));
    }

    private static void testOrders() throws Exception {
        System.out.println("\n--- Orders ---");
        OrderManager orderManager = new OrderManager();
        Customer customer = newCustomer("orders@example.com");
        Product phone = phone();

        checkThrows("Checkout with empty cart fails", EmptyCartException.class,
                () -> orderManager.placeOrder(customer, new CashOnDelivery()));

        customer.getCart().addItem(phone, 2);
        checkThrows("Failed payment throws PaymentFailedException", PaymentFailedException.class,
                () -> orderManager.placeOrder(customer, new UpiPayment("bad")));
        check("Failed payment leaves stock unchanged", phone.getStockQuantity() == 10);
        check("Failed payment keeps the cart", customer.getCart().getTotalUnitCount() == 2);

        double expectedTotal = customer.getCart().getGrandTotal();
        Order order = orderManager.placeOrder(customer, new UpiPayment("good@bank"));
        check("Order starts as CONFIRMED", order.getStatus() == OrderStatus.CONFIRMED);
        check("Order total matches the cart total", order.getTotalAmount() == expectedTotal);
        check("Stock is reduced after the order", phone.getStockQuantity() == 8);
        check("Cart is emptied after the order", customer.getCart().isEmpty());
        check("Order is stored for the customer",
                orderManager.getOrdersForCustomer(customer.getCustomerId()).size() == 1);

        Customer other = newCustomer("other@example.com");
        check("Another customer cannot see the order",
                !orderManager.findOrderForCustomer(order.getOrderId(), other.getCustomerId()).isPresent());

        check("Confirmed order can be cancelled", orderManager.cancelOrder(order));
        check("Cancelling restores stock", phone.getStockQuantity() == 10);
        check("Cancelled order has CANCELLED status", order.getStatus() == OrderStatus.CANCELLED);
        check("Cancelled order cannot be cancelled again", !orderManager.cancelOrder(order));

        other.getCart().addItem(shirt(), 1);
        Order secondOrder = orderManager.placeOrder(other, new CashOnDelivery());
        orderManager.advanceStatus(secondOrder);
        check("Status advances CONFIRMED to SHIPPED", secondOrder.getStatus() == OrderStatus.SHIPPED);
        check("Shipped order cannot be cancelled", !orderManager.cancelOrder(secondOrder));
        orderManager.advanceStatus(secondOrder);
        orderManager.advanceStatus(secondOrder);
        check("DELIVERED is the final status", secondOrder.getStatus() == OrderStatus.DELIVERED);
        check("Order IDs are unique", !order.getOrderId().equals(secondOrder.getOrderId()));

        Customer bigSpender = newCustomer("big@example.com");
        bigSpender.getCart().addItem(phone, 1);
        checkThrows("COD refused for a large order (about 53100)", PaymentFailedException.class,
                () -> orderManager.placeOrder(bigSpender, new CashOnDelivery()));
        check("Refused COD order keeps the cart", !bigSpender.getCart().isEmpty());
    }

    private static void testCustomersAndWishlist() throws Exception {
        System.out.println("\n--- Customers and wishlist ---");
        CustomerManager manager = new CustomerManager();
        Customer customer = manager.registerCustomer("Asha", "Asha@Example.com", "9876543210", "Street 1");
        check("E-mail is stored in lower case", customer.getEmail().equals("asha@example.com"));
        check("Customer IDs start with CUST", customer.getCustomerId().startsWith("CUST"));
        check("Login lookup ignores case", manager.findByEmail("ASHA@example.com").isPresent());
        checkThrows("Duplicate e-mail is rejected", InvalidDataException.class,
                () -> manager.registerCustomer("Other", "asha@example.com", "9876543210", "Street 2"));
        checkThrows("Invalid e-mail is rejected", InvalidDataException.class,
                () -> manager.registerCustomer("Bob", "bob-at-mail", "9876543210", "Street 3"));
        checkThrows("Short phone number is rejected", InvalidDataException.class,
                () -> manager.registerCustomer("Bob", "bob@mail.com", "12345", "Street 3"));
        checkThrows("Empty name is rejected", InvalidDataException.class,
                () -> manager.registerCustomer(" ", "bob@mail.com", "9876543210", "Street 3"));

        Wishlist wishlist = customer.getWishlist();
        Product book = book();
        check("Wishlist add succeeds", wishlist.add(book));
        check("Wishlist rejects duplicates", !wishlist.add(book));
        check("Wishlist contains is case-insensitive", wishlist.contains("b1"));
        check("Wishlist remove succeeds", wishlist.remove("B1"));
        check("Wishlist is empty again", wishlist.isEmpty());
    }
}
