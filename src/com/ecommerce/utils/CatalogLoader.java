package com.ecommerce.utils;

import com.ecommerce.exceptions.InvalidDataException;
import com.ecommerce.products.ProductCatalog;
import com.ecommerce.products.ProductFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Reads the product catalog from a CSV text file.
 *
 * <p>Blank lines and lines starting with {@code #} are ignored. A bad line is
 * reported as a warning and skipped, so one typo never blocks the whole store.</p>
 */
public final class CatalogLoader {

    private CatalogLoader() {
        // Utility class: no instances allowed.
    }

    /**
     * Loads all valid products from the given file.
     *
     * @param filePath path to the catalog CSV file
     * @return a catalog holding every valid product found
     * @throws IOException if the file cannot be opened or read
     */
    public static ProductCatalog loadFromFile(String filePath) throws IOException {
        ProductCatalog catalog = new ProductCatalog();
        int lineNumber = 0;

        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmedLine = line.trim();

                // Step 1: skip blank lines and comments.
                if (trimmedLine.isEmpty() || trimmedLine.startsWith("#")) {
                    continue;
                }

                // Step 2: build a product from the line; skip it if it is invalid.
                try {
                    catalog.addProduct(ProductFactory.createFromCsvLine(trimmedLine));
                } catch (InvalidDataException e) {
                    System.err.println("Warning: skipped line " + lineNumber + " - " + e.getMessage());
                }
            }
        }
        return catalog;
    }
}
