package com.ecommerce;

import com.ecommerce.customers.CustomerManager;
import com.ecommerce.exceptions.InvalidDataException;
import com.ecommerce.orders.OrderManager;
import com.ecommerce.products.ProductCatalog;
import com.ecommerce.ui.ConsoleMenu;
import com.ecommerce.utils.AppConstants;
import com.ecommerce.utils.CatalogLoader;
import com.ecommerce.utils.InputReader;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Entry point of the E-commerce System.
 *
 * <p>Main only wires the pieces together and starts the menu:</p>
 * <ol>
 *   <li>Load the product catalog from the CSV file.</li>
 *   <li>Create the customer and order managers.</li>
 *   <li>Hand everything to {@link ConsoleMenu}, which talks to the user.</li>
 * </ol>
 *
 * <p>Usage: {@code java com.ecommerce.Main [path-to-catalog.csv]}</p>
 */
public class Main {

    public static void main(String[] args) {
        useUtf8Output();

        // Step 1: choose the catalog file (a command-line argument overrides the default).
        String catalogPath = (args.length > 0) ? args[0] : AppConstants.DEFAULT_CATALOG_PATH;

        try {
            // Step 2: load the products.
            ProductCatalog catalog = CatalogLoader.loadFromFile(catalogPath);
            System.out.println("Loaded " + catalog.size() + " products from " + catalogPath);

            // Step 3: create the managers and add one demo customer for quick testing.
            CustomerManager customerManager = new CustomerManager();
            customerManager.registerCustomer("Demo User", "demo@example.com", "9876543210",
                    "12 Gandhi Road, Coimbatore");
            OrderManager orderManager = new OrderManager();

            // Step 4: start the menu.
            new ConsoleMenu(catalog, customerManager, orderManager, new InputReader()).start();

        } catch (IOException e) {
            System.err.println("Could not read the product catalog '" + catalogPath + "': " + e.getMessage());
            System.err.println("Run the program from the project root folder so that data/products.csv is found.");
        } catch (InvalidDataException e) {
            System.err.println("Setup error: " + e.getMessage());
        }
    }

    /** Makes the rupee sign display correctly on consoles that default to another encoding. */
    private static void useUtf8Output() {
        try {
            System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, "UTF-8"));
        } catch (IOException e) {
            // If UTF-8 is unavailable, keep the default output stream.
        }
    }
}
