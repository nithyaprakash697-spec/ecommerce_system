package com.ecommerce.utils;

import java.util.Scanner;

/**
 * Reads and validates keyboard input so the menu code never has to deal with
 * {@code Scanner} details or number-format errors.
 *
 * <p>If the input stream ends (for example when input is piped from a file),
 * the underlying {@code Scanner} throws {@link java.util.NoSuchElementException},
 * which the menu catches to exit cleanly.</p>
 */
public class InputReader {

    /**
     * When the program is started with {@code -Decommerce.echoInput=true}, every typed
     * line is printed back. This makes transcripts of piped (non-interactive) test
     * runs readable. It is off by default.
     */
    private static final boolean ECHO_INPUT = Boolean.getBoolean("ecommerce.echoInput");

    private final Scanner scanner = new Scanner(System.in);

    /**
     * Shows a prompt and returns the trimmed line the user typed (may be empty).
     *
     * @param prompt the text shown before waiting for input
     * @return the trimmed input line
     */
    public String readLine(String prompt) {
        System.out.print(prompt);
        String line = scanner.nextLine().trim();
        if (ECHO_INPUT) {
            System.out.println(line);
        }
        return line;
    }

    /**
     * Keeps asking until the user types a non-empty line.
     *
     * @param prompt the text shown before waiting for input
     * @return a non-empty, trimmed line
     */
    public String readNonEmptyLine(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("This field cannot be empty. Please try again.");
        }
    }

    /**
     * Keeps asking until the user types a whole number inside the given range.
     *
     * @param prompt the text shown before waiting for input
     * @param min    smallest accepted value (inclusive)
     * @param max    largest accepted value (inclusive)
     * @return a valid whole number between {@code min} and {@code max}
     */
    public int readInt(String prompt, int min, int max) {
        while (true) {
            String text = readLine(prompt);
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }
}
