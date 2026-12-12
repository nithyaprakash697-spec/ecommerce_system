# Testing Documentation

## 1. Testing Approach

The project is tested in two ways:

| Type | What it checks | Evidence |
|------|----------------|----------|
| **Automated tests** (`tests/com/ecommerce/TestRunner.java`) | Each class and rule on its own, without typing anything | `docs/test_results.txt`: **90 passed, 0 failed** |
| **Manual / scenario tests** (running the menu program) | The full customer journey and the error messages a user sees | `docs/sample_run_happy_path.txt`, `docs/sample_run_error_cases.txt`, screenshots |

The automated runner uses plain Java (no JUnit needed), so it runs anywhere the project compiles.

### How to run the automated tests
```bash
./run.sh test          # Linux / macOS
run.bat test           # Windows
```
or manually:
```bash
javac -encoding UTF-8 -d out $(find src tests -name "*.java")
java -Dfile.encoding=UTF-8 -cp out com.ecommerce.TestRunner
```

### How the transcripts were produced
The menu program can read its input from a file and print every typed line back, which makes a readable record of a run:
```bash
java -Dfile.encoding=UTF-8 -Decommerce.echoInput=true -cp out com.ecommerce.Main < input.txt
```
(`-Decommerce.echoInput=true` is only for transcripts; it is off by default.)

---

## 2. Automated Test Summary

| Test group | Tests | What is verified |
|------------|-------|------------------|
| Inheritance and polymorphism | 9 | Correct discount per category, final price, tax per category, one `Product` loop giving category-specific behaviour |
| Product validation and stock | 7 | Invalid price/stock/ID rejected, stock reduce/increase, out-of-stock error, static counter |
| ProductFactory (CSV parsing) | 8 | Each type creates the right subclass, type is case-insensitive, unknown type / missing columns / bad number rejected |
| ProductCatalog | 7 | Find by ID (any case), not-found error, duplicate ID rejected, search, category filter, category list |
| ShoppingCart | 17 | Add, merge, stock limit, zero quantity, subtotal, mixed-tax, free shipping, shipping fee, grand total, update, remove |
| Payments | 10 | Valid/invalid UPI, card, COD; unique transaction IDs; card number masked; COD limit |
| Orders | 20 | Empty-cart checkout, failed payment keeps cart and stock, successful order, stock reduction, cancel restores stock, status flow, privacy between customers, COD refusal |
| Customers and wishlist | 12 | Registration, lower-case e-mail, case-insensitive login, duplicate / invalid e-mail / short phone / empty name, wishlist duplicates |
| **Total** | **90** | **All passed** |

---

## 3. Test Cases (Selected, with Expected and Actual Results)

### 3.1 Polymorphism and pricing

| ID | Test case | Input | Expected | Actual |
|----|-----------|-------|----------|--------|
| TC-01 | Electronics discount | Price ₹50,000 | Discount ₹5,000.00 (10%) | Pass |
| TC-02 | Clothing discount | Price ₹1,200 | Discount ₹180.00 (15%) | Pass |
| TC-03 | Book discount | Price ₹800 | Discount ₹80.00 (10%) | Pass |
| TC-04 | Electronics tax | Final price ₹45,000 | ₹8,100.00 (18%) | Pass |
| TC-05 | Clothing tax | Final price ₹1,020 | ₹122.40 (12%) | Pass |
| TC-06 | Book tax | Final price ₹720 | ₹36.00 (5%) | Pass |
| TC-07 | Mixed list through `Product` type | phone, shirt, book | "Electronics; Clothing; Books" | Pass |

### 3.2 Shopping cart

| ID | Test case | Steps | Expected | Actual |
|----|-----------|-------|----------|--------|
| TC-08 | Add new item | Add shirt × 2 | Cart not empty | Pass |
| TC-09 | Same product again | Add shirt × 3 more | One line, quantity 5 | Pass |
| TC-10 | Exceed stock (combined) | Cart has 5 of 10; add 6 | `OutOfStockException` | Pass |
| TC-11 | Invalid quantity | Add quantity 0 | `IllegalArgumentException` | Pass |
| TC-12 | Subtotal | 5 × ₹1,020 | ₹5,100.00 | Pass |
| TC-13 | Free shipping | Subtotal ≥ ₹1,000 | Shipping ₹0 | Pass |
| TC-14 | Shipping fee | Subtotal ₹450 | Shipping ₹50 | Pass |
| TC-15 | Grand total | ₹450 + ₹22.50 tax + ₹50 | ₹522.50 | Pass |
| TC-16 | Mixed tax rates | Shirt + phone | Tax = ₹122.40 + ₹8,100.00 | Pass |
| TC-17 | Update quantity to 0 | `updateQuantity("C1", 0)` | Line removed | Pass |
| TC-18 | Update missing product | ID not in cart | `ProductNotFoundException` | Pass |

### 3.3 Checkout and orders

| ID | Test case | Steps | Expected | Actual |
|----|-----------|-------|----------|--------|
| TC-19 | Empty cart checkout | Checkout with nothing in cart | `EmptyCartException` | Pass |
| TC-20 | Failed payment | Invalid UPI ID | Exception; stock unchanged; cart kept | Pass |
| TC-21 | Successful order | Valid UPI | Order `CONFIRMED`; total equals cart total | Pass |
| TC-22 | Stock after order | Buy 2 of 10 | Stock 8 | Pass |
| TC-23 | Cart after order | After success | Cart empty | Pass |
| TC-24 | Privacy | Other customer looks up the order | Not found | Pass |
| TC-25 | Cancel order | Cancel a `CONFIRMED` order | Cancelled; stock back to 10 | Pass |
| TC-26 | Cancel twice | Cancel again | Refused | Pass |
| TC-27 | Cancel shipped order | Advance to `SHIPPED`, then cancel | Refused | Pass |
| TC-28 | Status flow | Advance three times | `CONFIRMED` → `SHIPPED` → `DELIVERED`, stays at `DELIVERED` | Pass |
| TC-29 | COD over the limit | ~₹53,100 order by COD | `PaymentFailedException`; cart kept | Pass |

### 3.4 Payments

| ID | Test case | Input | Expected | Actual |
|----|-----------|-------|----------|--------|
| TC-30 | Valid UPI | `student@bank` | Transaction ID `TXN…` | Pass |
| TC-31 | Invalid UPI | `nope` | `PaymentFailedException` | Pass |
| TC-32 | Valid card | `1234 5678 9012 3456` | Success; shows only `3456` | Pass |
| TC-33 | Short card number | `1234` | `PaymentFailedException` | Pass |
| TC-34 | Missing card holder | blank name | `PaymentFailedException` | Pass |
| TC-35 | COD at limit boundary | ₹50,000.01 | Refused | Pass |
| TC-36 | Unique transaction IDs | two payments | Different IDs | Pass |

### 3.5 Customers, wishlist and catalog

| ID | Test case | Input | Expected | Actual |
|----|-----------|-------|----------|--------|
| TC-37 | E-mail stored in lower case | `Asha@Example.com` | `asha@example.com` | Pass |
| TC-38 | Duplicate e-mail | register twice | `InvalidDataException` | Pass |
| TC-39 | Invalid e-mail | `bob-at-mail` | `InvalidDataException` | Pass |
| TC-40 | Short phone number | `12345` | `InvalidDataException` | Pass |
| TC-41 | Wishlist duplicate | add same book twice | Second add refused | Pass |
| TC-42 | Find by ID, any case | `e1` | Product found | Pass |
| TC-43 | Unknown product ID | `NOPE` | `ProductNotFoundException` | Pass |
| TC-44 | Duplicate product ID | add same ID twice | `InvalidDataException` | Pass |

### 3.6 File loading (ProductFactory)

| ID | Test case | Input line | Expected | Actual |
|----|-----------|-----------|----------|--------|
| TC-45 | Electronics line | `ELECTRONICS,E9,TV,20000,Smart TV,5,Brand,12` | `ElectronicsProduct` | Pass |
| TC-46 | Lower-case type | `book,B8,...` | `BookProduct` | Pass |
| TC-47 | Unknown type | `TOY,T1,Car,100,Toy,5` | `InvalidDataException` | Pass |
| TC-48 | Too few columns | `BOOK,B1,Name` | `InvalidDataException` | Pass |
| TC-49 | Not a number | price `abc` | `InvalidDataException` | Pass |
| TC-50 | Missing category columns | electronics without warranty | `InvalidDataException` | Pass |

---

## 4. Manual Scenario Tests (Menu Program)

Full console transcripts are saved in `docs/`.

### Scenario A: Normal shopping journey (`sample_run_happy_path.txt`)

| Step | Action | Result seen |
|------|--------|-------------|
| 1 | Log in as `demo@example.com` | "Welcome back, Demo User!" |
| 2 | Browse all products | Table of 13 products with discount and final price |
| 3 | View details of `E001` | Electronics details: brand, warranty, tax |
| 4 | Add `E001` × 1, `C001` × 2 | "Added ... to your cart." |
| 5 | Enter quantity 99 | "Please enter a number between 1 and 20." (re-asked) |
| 6 | Add unknown ID `XYZ` | "No product found with ID 'XYZ'." |
| 7 | View cart | Table with subtotal, tax, shipping |
| 8 | Change `C001` quantity to 3 | "Cart updated." |
| 9 | Wishlist: add and move `B003` | Item appears in cart, leaves wishlist |
| 10 | Checkout with UPI ID `abc` | "Payment failed: 'abc' is not a valid UPI ID" and the cart is kept |
| 11 | Checkout with a valid card | Invoice printed, "ORDER CONFIRMED" |
| 12 | My orders → view details | Same invoice from history |
| 13 | My orders → cancel `ORD1000` | "cancelled. Items returned to stock" |
| 14 | Browse again | Stock of `E001` back to 50 |
| 15 | Profile, logout, exit | Profile shown, empty cart; clean exit |

**Checked amounts for this run:** subtotal ₹62,775.00; tax ₹9,202.95; shipping free; total **₹71,977.95**.

### Scenario B: Errors and validation (`sample_run_error_cases.txt`)

| Step | Action | Result seen |
|------|--------|-------------|
| 1 | Register with e-mail `asha` | "Registration failed: 'asha' is not a valid e-mail address." |
| 2 | Register with valid details | Account created, logged in |
| 3 | Checkout with an empty cart | "Your cart is empty. Add products before checkout." |
| 4 | Add 20 laptops, then 10 more | "Not enough stock for 'Laptop Pro 14'. Requested: 30, available: 25." |
| 5 | Checkout 20 laptops by Cash on Delivery | "Cash on Delivery is only available up to ₹50000.00." |
| 6 | Checkout the same cart by UPI | Order confirmed |
| 7 | Advance status, then try to cancel | "This order can no longer be cancelled (status: Shipped)." |
| 8 | Log in with unknown e-mail | "No customer found with that e-mail. Please register first." |

### Scenario C: Missing catalog file
Run the program from a different folder. Expected: a clear message ("Could not read the product catalog ... Run the program from the project root folder") instead of a crash.

---

## 5. Validation Summary

| Area | Protection |
|------|------------|
| Menu input | Non-numbers and out-of-range numbers are rejected and re-asked |
| Stock | Checked when adding, when updating, and again at checkout |
| Payments | Each method validates its own details; failure changes nothing |
| Customer data | Name, e-mail, phone and address validated; duplicates refused |
| Catalog file | Bad lines are reported with the line number and skipped |
| Constructors | Invalid price, stock, warranty or page count throw `IllegalArgumentException` |
| Order privacy | A customer can only open or cancel their own orders |

---

## 6. Test Result

```
Tests passed: 90
Tests failed: 0
```

Full output: [`test_results.txt`](test_results.txt)

**Testing tools:** JDK 21 (code compiled with `--release 11` to confirm Java 11 compatibility), plain-Java test runner, console transcripts.

---

## 7. Known Limitations
- Customers, carts and orders are kept in memory and reset when the program ends.
- Money uses `double` with rounding at each step; production systems should use `BigDecimal`.
- Tests are custom-written; a larger project would use JUnit and a build tool.
