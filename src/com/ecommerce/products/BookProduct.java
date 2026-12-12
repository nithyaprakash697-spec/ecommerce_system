package com.ecommerce.products;

/**
 * A book.
 *
 * <p>Adds author, ISBN, page count and genre, gives a 10% discount and is charged
 * 5% GST. (Rates are simplified for this learning project.)</p>
 */
public class BookProduct extends Product {

    private static final double DISCOUNT_RATE = 0.10;
    private static final double TAX_RATE = 0.05;

    private final String author;
    private final String isbn;
    private final int pageCount;
    private final String genre;

    /**
     * @param id            unique product code
     * @param name          book title
     * @param price         price before discount
     * @param description   short description
     * @param stockQuantity units available
     * @param author        author name
     * @param isbn          ISBN number
     * @param pageCount     number of pages; must be greater than zero
     * @param genre         genre, for example "Fiction"
     */
    public BookProduct(String id, String name, double price, String description,
                       int stockQuantity, String author, String isbn, int pageCount, String genre) {
        super(id, name, price, description, stockQuantity);
        if (pageCount <= 0) {
            throw new IllegalArgumentException("Page count must be greater than zero.");
        }
        this.author = author;
        this.isbn = isbn;
        this.pageCount = pageCount;
        this.genre = genre;
    }

    /** Books receive a 10% discount. */
    @Override
    public double calculateDiscount() {
        return roundToTwoDecimals(getPrice() * DISCOUNT_RATE);
    }

    @Override
    public double getTaxRate() {
        return TAX_RATE;
    }

    @Override
    public String getCategoryName() {
        return "Books";
    }

    @Override
    protected void displayCategoryDetails() {
        System.out.println("Author: " + author);
        System.out.println("ISBN: " + isbn);
        System.out.println("Pages: " + pageCount);
        System.out.println("Genre: " + genre);
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getPageCount() {
        return pageCount;
    }

    public String getGenre() {
        return genre;
    }
}
