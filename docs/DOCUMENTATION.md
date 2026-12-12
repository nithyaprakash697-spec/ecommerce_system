# E-commerce System: Technical Documentation

**Course:** Java Internship, Week 5 (Advanced OOP Concepts)
**Project:** E-commerce System with Product Hierarchy
**Version built:** Advanced (Option 3): customer accounts, wishlist and payment methods on top of the Standard version

---

## Table of Contents
1. [Introduction](#1-introduction)
2. [Requirements Coverage](#2-requirements-coverage)
3. [System Architecture](#3-system-architecture)
4. [Package and Class Reference](#4-package-and-class-reference)
5. [Key Algorithms Explained Step by Step](#5-key-algorithms-explained-step-by-step)
6. [Data Source: the Product Catalog File](#6-data-source-the-product-catalog-file)
7. [Error Handling and Validation](#7-error-handling-and-validation)
8. [Coding Standards and Naming Conventions](#8-coding-standards-and-naming-conventions)
9. [Design Decisions and Trade-offs](#9-design-decisions-and-trade-offs)
10. [Development Roadmap](#10-development-roadmap)
11. [How to Extend the System](#11-how-to-extend-the-system)
12. [Limitations and Future Work](#12-limitations-and-future-work)
13. [Glossary](#13-glossary)

---

## 1. Introduction

### 1.1 Purpose
The E-commerce System is a console application that simulates an online store. A customer can browse products, add them to a cart, pay, and manage orders. The project's main purpose is to practise **advanced object-oriented programming**: building a class hierarchy, using polymorphism, and organising a larger program into packages.

### 1.2 The problem it solves
An online store sells many kinds of items. Each kind shares some things (a name, a price, stock) but differs in others (electronics have a warranty, clothes have a size, books have an author) and follows different rules (discount and tax rates). Writing separate, unrelated code for each kind would repeat a lot and be hard to change. Inheritance and polymorphism solve this: shared code is written once in a parent class, and each child class adds or changes only what is different.

### 1.3 Scope
**Included:** product hierarchy, catalog loading from a file, search and browse, shopping cart, wishlist, customer accounts, three payment methods, order creation, order cancellation, order status tracking, discounts, taxes, shipping fee, automated tests.

**Not included:** a database, a graphical interface, real payment gateways, or saving customers and orders between runs (see section 12).

---

## 2. Requirements Coverage

Every item in the assignment's technical requirements is mapped to the code that satisfies it.

| # | Requirement | Where it is implemented |
|---|-------------|-------------------------|
| 1 | Abstract `Product` class with common attributes | `products/Product.java`: `id`, `name`, `price`, `description`, `stockQuantity` |
| 2 | Concrete classes `ElectronicsProduct`, `ClothingProduct`, `BookProduct` | `products/ElectronicsProduct.java`, `ClothingProduct.java`, `BookProduct.java` |
| 3 | Polymorphism to handle different product types | `ProductCatalog`, `ShoppingCart`, `CartItem` and `Order` only use the `Product` type; the right discount/tax/details run automatically |
| 4 | `ShoppingCart` class to manage products | `cart/ShoppingCart.java`, `cart/CartItem.java` |
| 5 | `Order` class for order management | `orders/Order.java`, `OrderManager.java`, `OrderStatus.java` |
| 6 | Discounts based on product type | `calculateDiscount()` overridden in each product subclass |
| 7 | Customer management system | `customers/Customer.java`, `CustomerManager.java`, `Wishlist.java` |
| 8 | Package structure for organised code | 9 packages under `src/com/ecommerce/` |

**Theory topics from the week:**

| Topic | Example in this project |
|-------|-------------------------|
| Inheritance and class hierarchies | `Product` → three subclasses; `PaymentMethod` → three subclasses |
| Method overriding and polymorphism | `calculateDiscount()`, `getTaxRate()`, `getCategoryName()`, `displayCategoryDetails()`, `validate()` |
| Abstract classes and methods | `Product`, `PaymentMethod` |
| Interfaces and implementation | `Discountable`, `Taxable` (implemented by `Product`) |
| Static vs instance members | Static counters (`Product.totalProductsCreated`, `Order.nextOrderNumber`, `Customer.nextCustomerNumber`, `PaymentMethod.nextTransactionNumber`); constants in `AppConstants` |
| Package organisation and imports | 9 packages, explicit imports, no wildcard imports |

**Deliverables checklist (from the assignment):**

| Deliverable | Status |
|-------------|--------|
| Complete OOP hierarchy with inheritance and polymorphism | Done |
| Abstract `Product` class with concrete implementations | Done |
| Shopping cart functionality | Done |
| Order management system | Done |
| Proper package organisation | Done |
| README, UML diagrams, documentation, test evidence, data folder | Done (see `docs/` and `data/`) |

---

## 3. System Architecture

### 3.1 Layers
The program is arranged in layers. A layer only uses the layers below it, never above.

```
┌───────────────────────────────────────────────┐
│  ui         ConsoleMenu                       │  talks to the user
├───────────────────────────────────────────────┤
│  Managers   OrderManager  CustomerManager     │  business workflows
│             ProductCatalog                    │
├───────────────────────────────────────────────┤
│  Domain     Product (+3)  ShoppingCart  Order │  the "things" in the store
│             Customer  Wishlist  PaymentMethod │
├───────────────────────────────────────────────┤
│  Support    interfaces  exceptions  utils     │  shared helpers
└───────────────────────────────────────────────┘
```

**Why layers?** The menu (`ConsoleMenu`) contains no business rules. If you later replace the console with a web page, the layers below stay exactly the same.

### 3.2 Main object relationships

| Relationship | Meaning |
|--------------|---------|
| `ElectronicsProduct` **is-a** `Product` | Inheritance |
| `Product` **implements** `Discountable`, `Taxable` | Interface implementation |
| `Customer` **has-a** `ShoppingCart` and **has-a** `Wishlist` | Composition (they live and die with the customer) |
| `CartItem` **has-a** `Product` | Association |
| `ShoppingCart` **has many** `CartItem` | Aggregation |
| `Order` **has many** `CartItem` (copies) | Aggregation (a snapshot, see 9.2) |
| `OrderManager` **has many** `Order` | Aggregation |

See [`UML_DIAGRAMS.md`](UML_DIAGRAMS.md) for the diagrams.

---

## 4. Package and Class Reference

### 4.1 `com.ecommerce` (root)
| Class | Role |
|-------|------|
| `Main` | Entry point. Loads the catalog, creates the managers, starts `ConsoleMenu`. Contains no business logic. |

### 4.2 `com.ecommerce.products`
| Class | Type | Role |
|-------|------|------|
| `Product` | abstract class | Shared attributes and behaviour of all products. Implements `Discountable` and `Taxable`. |
| `ElectronicsProduct` | class | Adds brand and warranty. 10% discount, 18% tax. |
| `ClothingProduct` | class | Adds size, color and material. 15% discount, 12% tax. |
| `BookProduct` | class | Adds author, ISBN, pages and genre. 10% discount, 5% tax. |
| `ProductFactory` | utility class | Builds the correct subclass from one CSV line. |
| `ProductCatalog` | class | Stores all products; find by ID, search by name, filter by category. |

**Important members of `Product`:**

| Member | Kind | Purpose |
|--------|------|---------|
| `calculateDiscount()` | abstract (from `Discountable`) | Each category defines its own discount |
| `getTaxRate()` | abstract (from `Taxable`) | Each category defines its own tax rate |
| `getCategoryName()` | abstract | Category label used in menus |
| `displayCategoryDetails()` | abstract, protected | Prints the category-specific attributes |
| `getFinalPrice()` | concrete | `price − calculateDiscount()` |
| `getTaxAmount()` | concrete | Tax on the discounted price |
| `displayInfo()` | concrete, `final` | Template method: common lines, then `displayCategoryDetails()` |
| `reduceStock(int)` / `increaseStock(int)` | concrete | Stock changes with validation |
| `getTotalProductsCreated()` | static | Counts all products created |

### 4.3 `com.ecommerce.cart`
| Class | Role |
|-------|------|
| `CartItem` | One cart line: a product and a quantity. Knows its own line total and line tax. |
| `ShoppingCart` | Add, update, remove, clear. Calculates subtotal, tax, shipping and grand total on demand. Prints the cart. |

### 4.4 `com.ecommerce.orders`
| Class | Role |
|-------|------|
| `OrderStatus` | Enum: `CONFIRMED` → `SHIPPED` → `DELIVERED`, or `CANCELLED`. Knows if cancelling is still allowed. |
| `Order` | An immutable-style snapshot of a purchase, with an invoice printout. |
| `OrderManager` | Checkout workflow, cancellation (restores stock), status changes, order lookup. |

### 4.5 `com.ecommerce.customers`
| Class | Role |
|-------|------|
| `Customer` | Profile data (validated) plus the customer's cart and wishlist. |
| `CustomerManager` | Registers customers (rejects duplicates) and finds them by e-mail or ID. |
| `Wishlist` | Saved products without duplicates. |

### 4.6 `com.ecommerce.payment`
| Class | Role |
|-------|------|
| `PaymentMethod` | Abstract parent. The `final` method `pay()` runs the fixed steps; subclasses supply `validate()` and `getMaskedDetails()`. |
| `UpiPayment` | Valid when the UPI ID looks like `name@bank`. |
| `CardPayment` | Valid when the card number has 16 digits and a holder name is given. Keeps only the last 4 digits. |
| `CashOnDelivery` | Valid only up to ₹50,000. |

### 4.7 `com.ecommerce.interfaces`
| Interface | Role |
|-----------|------|
| `Discountable` | `double calculateDiscount()` |
| `Taxable` | `double getTaxRate()` plus a `default` method `calculateTax(double)` |

### 4.8 `com.ecommerce.exceptions`
| Exception | Thrown when |
|-----------|-------------|
| `EcommerceException` | Parent of all the others |
| `OutOfStockException` | More units requested than available |
| `ProductNotFoundException` | Unknown product ID (catalog or cart) |
| `EmptyCartException` | Checkout with an empty cart |
| `PaymentFailedException` | Payment details or limits are not acceptable |
| `InvalidDataException` | Bad CSV line, invalid customer data, duplicates |

### 4.9 `com.ecommerce.utils`
| Class | Role |
|-------|------|
| `AppConstants` | Currency symbol, shipping fee, free-shipping limit, COD limit, default catalog path |
| `CatalogLoader` | Reads the CSV file, skipping comments, blank lines and invalid lines |
| `DisplayHelper` | Money formatting, headers, dividers, text truncation |
| `InputReader` | Safe keyboard input (re-asks until valid) |

### 4.10 `com.ecommerce.ui`
| Class | Role |
|-------|------|
| `ConsoleMenu` | All menus. One small private method per menu action. |

---

## 5. Key Algorithms Explained Step by Step

### 5.1 Loading the catalog (`CatalogLoader.loadFromFile`)
1. Open `data/products.csv` for reading in UTF-8.
2. Read one line at a time and count the line number.
3. Skip the line if it is blank or starts with `#` (a comment).
4. Send the line to `ProductFactory.createFromCsvLine`:
   1. Split the line at commas and trim each part.
   2. Read the six shared columns (type, id, name, price, description, stock).
   3. Look at the **type** column and create an `ElectronicsProduct`, `ClothingProduct` or `BookProduct`, reading the extra columns that type needs.
5. If anything is wrong (unknown type, missing column, text instead of a number, price ≤ 0, duplicate ID), print a warning with the line number and **continue** with the next line.
6. Return the finished `ProductCatalog`.

*Why skip instead of stopping?* One typo in one row should not prevent the whole store from opening.

### 5.2 Adding a product to the cart (`ShoppingCart.addItem`)
1. Reject quantities that are zero or negative.
2. Look up whether the product is already in the cart and how many units are there.
3. Work out the new total: units already in cart + units being added.
4. Ask the product `hasEnoughStock(newTotal)`. If not, throw `OutOfStockException`. This matters: if the cart already holds 20 of 25 units, adding 10 more must fail even though 10 ≤ 25.
5. If the product is new to the cart, create a `CartItem`. Otherwise increase the existing item's quantity.

### 5.3 Calculating cart totals
Totals are **not stored**. Each method recalculates from the current items, so the numbers can never be out of date.

| Value | Formula |
|-------|---------|
| Line total | `product.getFinalPrice() × quantity` |
| Subtotal | sum of all line totals |
| Line tax | `product.getTaxAmount() × quantity` (each product uses its own rate) |
| Shipping | `0` if the cart is empty or the subtotal ≥ ₹1000; otherwise ₹50 |
| Grand total | subtotal + total tax + shipping |

**Worked example A:** 1 × Smartphone X (₹50,000) and 2 × Cotton T-Shirt (₹1,200)

| Step | Smartphone X | Cotton T-Shirt |
|------|-------------|----------------|
| Price | ₹50,000.00 | ₹1,200.00 |
| Discount | 10% = ₹5,000.00 | 15% = ₹180.00 |
| Final price | ₹45,000.00 | ₹1,020.00 |
| Tax per unit | 18% = ₹8,100.00 | 12% = ₹122.40 |
| Quantity | 1 | 2 |
| Line total | ₹45,000.00 | ₹2,040.00 |
| Line tax | ₹8,100.00 | ₹244.80 |

Subtotal = ₹47,040.00. Tax = ₹8,344.80. Shipping = free (subtotal ≥ ₹1000). **Total = ₹55,384.80.**

**Worked example B:** 1 × The Alchemist (₹350): discount 10% → ₹315.00; tax 5% = ₹15.75; subtotal ₹315 is below ₹1000, so shipping = ₹50. **Total = ₹380.75.**

### 5.4 Checkout (`OrderManager.placeOrder`)
1. **Empty check:** an empty cart throws `EmptyCartException`.
2. **Stock re-check:** another purchase may have reduced stock since the items were added, so every line is checked again.
3. **Payment:** `paymentMethod.pay(grandTotal)` runs. This is where polymorphism helps: the manager does not know whether it is UPI, card or cash. If the payment is refused, an exception ends the method here and nothing below runs.
4. **Create the order:** the `Order` copies the cart's items and totals.
5. **Reduce stock:** each purchased quantity is removed from the product's stock.
6. **Save and clear:** the order is stored and the cart is emptied.

The order of steps is deliberate: **money is taken before stock changes, and stock only changes after the payment is accepted**, so a failed payment leaves the store and the cart exactly as they were (tested in `TestRunner`).

### 5.5 Payment (`PaymentMethod.pay`, Template Method)
1. Check the amount is greater than zero.
2. Call `validate(amount)`, which **each subclass implements differently**:
   - UPI: pattern check on the ID
   - Card: 16 digits and a holder name
   - Cash on Delivery: amount within the limit
3. Return a unique transaction ID (`TXN5000`, `TXN5001`, ...).

Because `pay()` is `final`, no subclass can skip the common steps.

### 5.6 Cancelling an order (`OrderManager.cancelOrder`)
1. Ask the order's status whether cancelling is still allowed (only `CONFIRMED`).
2. If not allowed, return `false` with no changes.
3. Otherwise add every purchased quantity back to the products' stock.
4. Set the status to `CANCELLED`.

### 5.7 Displaying a product (`Product.displayInfo`, Template Method)
1. Print the shared lines (ID, name, category, price, description, stock, discount, final price, tax).
2. Call `displayCategoryDetails()`. Java runs the version belonging to the object's real class: brand and warranty for electronics, size/color/material for clothing, author/ISBN/pages/genre for books.
3. Print a divider.

---

## 6. Data Source: the Product Catalog File

**Location:** `data/products.csv` (plain text, UTF-8)

| Product type | Columns |
|--------------|---------|
| `ELECTRONICS` | `type, id, name, price, description, stock, brand, warrantyMonths` |
| `CLOTHING` | `type, id, name, price, description, stock, size, color, material` |
| `BOOK` | `type, id, name, price, description, stock, author, isbn, pages, genre` |

**Rules**
- Lines starting with `#` are comments; blank lines are ignored.
- Do not use commas inside a field.
- IDs must be unique (compared ignoring case).
- Price must be greater than 0 and stock cannot be negative.

**Example**
```
ELECTRONICS,E001,Smartphone X,50000,Latest smartphone with 5G,50,TechBrand,24
CLOTHING,C001,Cotton T-Shirt,1200,100% Cotton T-Shirt,100,M,Blue,Cotton
BOOK,B001,Java Programming,800,Learn Java from scratch,75,John Doe,978-3-16-148410-0,400,Programming
```

The sample file has 13 products: 5 electronics, 4 clothing, 4 books. User shopping data (carts, wishlists, orders) lives in memory while the program runs.

---

## 7. Error Handling and Validation

### 7.1 Strategy
- **Business problems** (not enough stock, payment refused) use **checked exceptions** that extend `EcommerceException`. The compiler forces the caller to handle them.
- **Programming mistakes** (a negative price passed to a constructor) use `IllegalArgumentException`.
- **User typing mistakes** are handled before any business code runs: `InputReader` keeps asking until a valid number is entered.
- The menu catches exceptions and prints a **friendly message**; the program never crashes because of user input.

### 7.2 Validation rules

| Input | Rule | Where |
|-------|------|-------|
| Menu choice | Whole number inside the menu's range | `InputReader.readInt` |
| Quantity | 1 to 20 per add; total must not exceed stock | `ConsoleMenu`, `ShoppingCart` |
| Product ID | Must exist (case-insensitive) | `ProductCatalog.findById` |
| Customer name / address | Not empty | `Customer` |
| E-mail | Pattern `text@domain.ext`; unique | `Customer`, `CustomerManager` |
| Phone | Exactly 10 digits | `Customer` |
| UPI ID | Pattern `name@bank` | `UpiPayment` |
| Card number | Exactly 16 digits (spaces allowed); holder name required | `CardPayment` |
| Cash on Delivery | Order total at most ₹50,000 | `CashOnDelivery` |
| Catalog line | Known type, enough columns, valid numbers | `ProductFactory` |

### 7.3 Input at the end of a stream
If input ends unexpectedly (for example, piped from a file), the program exits cleanly instead of showing an error trace. This is what allows the automated transcripts in `docs/`.

---

## 8. Coding Standards and Naming Conventions

Consistent naming makes code easier to read. This project follows the standard Java conventions:

| Element | Convention | Examples |
|---------|------------|----------|
| Packages | all lowercase, no underscores | `com.ecommerce.products` |
| Classes and interfaces | `PascalCase` nouns | `ShoppingCart`, `PaymentMethod`, `Discountable` |
| Interfaces describing ability | adjective ending in *-able* | `Discountable`, `Taxable` |
| Methods | `camelCase`, start with a verb | `addItem`, `calculateDiscount`, `placeOrder` |
| Getters / boolean queries | `getX`, `isX`, `hasX` | `getFinalPrice`, `isEmpty`, `hasEnoughStock` |
| Variables and fields | `camelCase`, meaningful names | `stockQuantity`, `newTotalQuantity`, `currentCustomer` |
| Boolean variables | start with `is`, `has`, `can` | `isRunning`, `isCardNumberValid` |
| Constants | `UPPER_SNAKE_CASE`, `static final` | `SHIPPING_FEE`, `DISCOUNT_RATE` |
| Enum values | `UPPER_SNAKE_CASE` | `CONFIRMED`, `CANCELLED` |
| Exceptions | end with `Exception` | `OutOfStockException` |
| Files | match the public class name | `Order.java` |

**Other standards used**
- Every class and every non-trivial public method has a **Javadoc comment** explaining its purpose, parameters, return value and exceptions (simple getters are self-explanatory and are left short).
- Long methods are broken into small private methods that each do one thing (for example, one handler method per menu option).
- **Step comments** (`// Step 1: ...`) mark the stages of the important workflows.
- No "magic numbers": fixed values are named constants.
- Fields are `private`; subclasses use getters (encapsulation).
- `@Override` is used on every overriding method so the compiler catches spelling mistakes.

---

## 9. Design Decisions and Trade-offs

### 9.1 Why `Product` is abstract
A generic "product" that is not Electronics, Clothing or a Book does not exist in this store. Making the class abstract stops anyone from creating one by accident (`new Product(...)` does not compile) and forces each subclass to define its discount and tax.

### 9.2 Why an order copies the cart's items
If an order kept pointing at the live cart, clearing the cart after checkout would erase the order's items. The `Order` constructor therefore copies each item and each total. A placed order is a record of what happened and does not change later.

### 9.3 Why totals are calculated, not stored
A stored `totalAmount` must be updated after every add, remove and update; forgetting one place creates wrong totals. Calculating on demand removes that whole class of bug.

### 9.4 Why a Factory builds products from the file
`CatalogLoader` only reads lines; `ProductFactory` knows how to turn a line into a product. Adding a new product type later means changing the factory, not the loader or the menu.

### 9.5 Why checked exceptions for business rules
Situations such as "out of stock" are expected, not bugs. Checked exceptions make the compiler remind every caller to handle them.

### 9.6 Tax by product type instead of one flat rate
The assignment's sample code adds a flat 18% GST on the whole order. This project applies a rate per category (through the `Taxable` interface) so that polymorphism also drives tax. The rates are simplified for learning and are not tax advice.

### 9.7 Security habits in the payment classes
The card number is checked in the constructor and then discarded; only the last four digits are kept. The invoice shows only those four digits.

### 9.8 Trade-offs accepted
| Decision | Trade-off |
|----------|-----------|
| Data kept in memory | Simple and fast, but customers and orders are lost when the program closes |
| Money stored as `double` | Easy for learning; real systems use `BigDecimal` to avoid rounding drift. Rounding to two decimals is applied at each step to limit the effect. |
| Console interface | Easy to test and demo; less friendly than a GUI |

---

## 10. Development Roadmap

How the project was built, following the week's day-by-day plan:

| Days | Step | Result |
|------|------|--------|
| 1–2 | **Class hierarchy design:** list shared and different attributes; draw the UML; create abstract `Product` and the three subclasses; add `Discountable`/`Taxable` | `products/`, `interfaces/` |
| 3–4 | **Cart and orders:** `CartItem`, `ShoppingCart`, `Order`, `OrderStatus`, `OrderManager`; stock checks | `cart/`, `orders/` |
| 5 | **Customers:** `Customer`, `CustomerManager`, `Wishlist`; validation | `customers/` |
| 6–7 | **Advanced features:** discounts and taxes by category, shipping rule, payment methods, exceptions, file loading, menu, tests, documentation, package clean-up | `payment/`, `exceptions/`, `utils/`, `ui/`, `tests/`, `docs/` |

---

## 11. How to Extend the System

### 11.1 Add a new product type (example: `FurnitureProduct`)
1. Create `FurnitureProduct extends Product` in the `products` package.
2. Add its own fields and constructor (call `super(...)` first).
3. Implement the four abstract members: `calculateDiscount()`, `getTaxRate()`, `getCategoryName()`, `displayCategoryDetails()`.
4. Add a `case "FURNITURE":` to `ProductFactory.createFromCsvLine`.
5. Add rows to `data/products.csv`.

The cart, orders, catalog and menu need **no changes**. That is the benefit of polymorphism.

### 11.2 Add a new payment method (example: `NetBankingPayment`)
1. Create `NetBankingPayment extends PaymentMethod`.
2. Implement `validate(double amount)` and `getMaskedDetails()`.
3. Add it as a new option in `ConsoleMenu.choosePaymentMethod()`.

### 11.3 Change a business rule
Shipping fee, free-shipping limit and the COD limit live in `AppConstants`. Discount and tax rates live as constants at the top of each product subclass.

---

## 12. Limitations and Future Work
- Save customers, orders and stock to files or a database
- Admin menu (add products, update stock, view all orders)
- Coupon codes and seasonal sales
- `BigDecimal` for money
- Password-protected login
- Unit tests with JUnit and a build tool such as Maven
- A GUI (JavaFX) or web interface reusing the same classes

---

## 13. Glossary

| Term | Meaning |
|------|---------|
| Abstract class | A class that cannot be instantiated and may contain methods without a body |
| Inheritance | A subclass receives the fields and methods of its parent (`extends`) |
| Polymorphism | One call (`product.calculateDiscount()`) behaves differently depending on the object's real class |
| Override | A subclass replaces a parent method with its own version |
| Interface | A contract listing methods a class promises to provide (`implements`) |
| Static member | Belongs to the class itself, shared by all objects |
| Template Method | A parent method fixes the steps of a process and lets subclasses fill in some steps |
| Factory | A class whose job is to create objects of the right type |
| Composition | An object that owns another (a customer owns a cart) |
| Snapshot | A copy of data taken at one moment that does not change afterwards |
| GST | Goods and Services Tax |
| COD | Cash on Delivery |
