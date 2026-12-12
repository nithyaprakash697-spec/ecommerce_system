package com.ecommerce.products;

import com.ecommerce.exceptions.InvalidDataException;

/**
 * Builds the correct {@link Product} subclass from one line of the catalog file.
 *
 * <p>This is the Factory pattern: the rest of the program never needs to know
 * which constructor to call. It only asks the factory for a {@code Product}.</p>
 *
 * <p>Expected CSV layouts (the first six columns are the same for every type):</p>
 * <pre>
 * ELECTRONICS,id,name,price,description,stock,brand,warrantyMonths
 * CLOTHING,id,name,price,description,stock,size,color,material
 * BOOK,id,name,price,description,stock,author,isbn,pages,genre
 * </pre>
 */
public final class ProductFactory {

    private static final int COMMON_FIELD_COUNT = 6;
    private static final int ELECTRONICS_FIELD_COUNT = 8;
    private static final int CLOTHING_FIELD_COUNT = 9;
    private static final int BOOK_FIELD_COUNT = 10;

    private ProductFactory() {
        // Utility class: no instances allowed.
    }

    /**
     * Converts one CSV line into a product object.
     *
     * @param csvLine a non-empty line from the catalog file
     * @return the matching {@code ElectronicsProduct}, {@code ClothingProduct} or {@code BookProduct}
     * @throws InvalidDataException if the type is unknown, columns are missing,
     *                              or a number cannot be read
     */
    public static Product createFromCsvLine(String csvLine) throws InvalidDataException {
        // Step 1: split the line into columns and remove stray spaces.
        String[] fields = csvLine.split(",", -1);
        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].trim();
        }
        if (fields.length < COMMON_FIELD_COUNT) {
            throw new InvalidDataException("Line has too few columns: " + csvLine);
        }

        try {
            // Step 2: read the six columns every product type shares.
            String type = fields[0].toUpperCase();
            String id = fields[1];
            String name = fields[2];
            double price = Double.parseDouble(fields[3]);
            String description = fields[4];
            int stock = Integer.parseInt(fields[5]);

            // Step 3: choose the subclass using the type column.
            switch (type) {
                case "ELECTRONICS":
                    requireColumns(fields, ELECTRONICS_FIELD_COUNT, type);
                    return new ElectronicsProduct(id, name, price, description, stock,
                            fields[6], Integer.parseInt(fields[7]));
                case "CLOTHING":
                    requireColumns(fields, CLOTHING_FIELD_COUNT, type);
                    return new ClothingProduct(id, name, price, description, stock,
                            fields[6], fields[7], fields[8]);
                case "BOOK":
                    requireColumns(fields, BOOK_FIELD_COUNT, type);
                    return new BookProduct(id, name, price, description, stock,
                            fields[6], fields[7], Integer.parseInt(fields[8]), fields[9]);
                default:
                    throw new InvalidDataException("Unknown product type '" + type + "'.");
            }
        } catch (NumberFormatException e) {
            throw new InvalidDataException("A number could not be read in line: " + csvLine);
        } catch (IllegalArgumentException e) {
            // Thrown by the product constructors when a value breaks a rule.
            throw new InvalidDataException(e.getMessage());
        }
    }

    private static void requireColumns(String[] fields, int required, String type)
            throws InvalidDataException {
        if (fields.length < required) {
            throw new InvalidDataException(type + " lines need " + required
                    + " columns but this one has " + fields.length + ".");
        }
    }
}
