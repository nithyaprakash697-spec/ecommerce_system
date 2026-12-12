# E-commerce System (Java, Week 5: Advanced OOP)

A console-based online store written in Java. Customers can browse a product catalog, fill a shopping cart, save items to a wishlist, pay with UPI, card or cash on delivery, and track or cancel their orders.

The project is built to show the main ideas of **Week 5: Advanced OOP**: inheritance, polymorphism, abstract classes, interfaces, static members and package organisation.

**Project level:** Advanced version (Option 3): product hierarchy, cart, orders, discounts, taxes, customer accounts, wishlist and payment methods.

---

## 1. Project Overview

### Goals
- Model different kinds of products with **one abstract `Product` class** and three subclasses: `ElectronicsProduct`, `ClothingProduct`, `BookProduct`.
- Use **polymorphism** so the cart, catalog and orders work with any product type without checking which one it is.
- Calculate **discounts and taxes by product type** (each category has its own rule).
- Manage **customers, carts, wishlists and orders** in separate, focused classes.
- Keep the code **modular**: nine packages, each with one clear job.

### Main features

| Area | What the user can do |
|------|----------------------|
| Products | Browse by category, search by name, view full details |
| Cart | Add, change quantity, remove, clear; live totals with discount, tax and shipping |
| Wishlist | Save products, remove them, move a product to the cart |
| Checkout | Pay by UPI, card or cash on delivery; payment rules are checked |
| Orders | Invoice, order history, cancel (stock is restored), status tracking demo |
| Customers | Register, log in by e-mail, view profile |
| Data | Product catalog is read from `data/products.csv` (bad lines are skipped with a warning) |

### Business rules (simplified for learning)

| Category | Discount | Tax (GST) |
|----------|----------|-----------|
| Electronics | 10% | 18% |
| Clothing | 15% | 12% |
| Books | 10% | 5% |

- Tax is charged on the **discounted** price.
- Shipping is **free** when the subtotal is ₹1000 or more, otherwise ₹50.
- Cash on Delivery is allowed only up to ₹50,000.

---

## 2. Setup Instructions

### Requirements
- **JDK 11 or newer** (check with `java -version` and `javac -version`)
- No external libraries

### Step 1: Get the project
```bash
git clone <your-repository-url>
cd ECommerceSystem
```

### Step 2: Compile
Run this from the **project root folder** (the folder that contains `src`, `data` and `docs`).

**Windows (Command Prompt):**
```bat
mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
```

**Linux / macOS:**
```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
```

### Step 3: Run
```bash
java -Dfile.encoding=UTF-8 -cp out com.ecommerce.Main
```
Or use the ready-made scripts: `run.bat` (Windows) or `./run.sh` (Linux/macOS). They compile and run in one step.

> **Important:** start the program from the project root so that `data/products.csv` can be found. You can also pass another catalog file: `java -cp out com.ecommerce.Main path/to/catalog.csv`.

### Step 4: Log in
A demo customer is created automatically so you can test quickly:

- **E-mail:** `demo@example.com`
- Or choose **Register** to create your own account.

### Running in an IDE (IntelliJ IDEA / Eclipse / VS Code)
1. Open the project folder and mark `src` as the **sources root**.
2. Set the **working directory** of the run configuration to the project root.
3. Run `com.ecommerce.Main`.

### Troubleshooting

| Problem | Fix |
|---------|-----|
| `Could not read the product catalog` | Run from the project root, or pass the catalog path as an argument |
| `₹` shows as `?` or strange symbols | Use `-Dfile.encoding=UTF-8`; on Windows run `chcp 65001` first |
| `javac` is not recognised | Install a JDK (not only a JRE) and add it to `PATH` |

---

## 3. Code Structure

```
ECommerceSystem/
├── README.md                      Project overview and setup (this file)
├── run.sh / run.bat               Compile-and-run scripts
├── data/
│   └── products.csv               Product catalog (13 sample products)
├── docs/
│   ├── DOCUMENTATION.md           Full technical documentation
│   ├── UML_DIAGRAMS.md            Class, hierarchy, package and sequence diagrams
│   ├── INHERITANCE_AND_POLYMORPHISM.md   OOP concepts with code examples
│   ├── TESTING.md                 Test plan, test cases and results
│   ├── test_results.txt           Output of the automated tests (90 passed)
│   ├── sample_run_happy_path.txt  Console transcript: normal shopping flow
│   ├── sample_run_error_cases.txt Console transcript: errors and validation
│   └── screenshots/               Screenshots of the running program
├── src/com/ecommerce/
│   ├── Main.java                  Program entry point
│   ├── products/                  Product, ElectronicsProduct, ClothingProduct, BookProduct,
│   │                              ProductFactory, ProductCatalog
│   ├── cart/                      CartItem, ShoppingCart
│   ├── orders/                    Order, OrderStatus, OrderManager
│   ├── customers/                 Customer, CustomerManager, Wishlist
│   ├── payment/                   PaymentMethod, UpiPayment, CardPayment, CashOnDelivery
│   ├── interfaces/                Discountable, Taxable
│   ├── exceptions/                EcommerceException and 5 specific exceptions
│   ├── utils/                     AppConstants, CatalogLoader, DisplayHelper, InputReader
│   └── ui/                        ConsoleMenu
└── tests/com/ecommerce/
    └── TestRunner.java            90 automated checks (no extra libraries needed)
```

### One-line purpose of each package

| Package | Responsibility |
|---------|----------------|
| `products` | What is sold, and how each category prices itself |
| `cart` | What the customer wants to buy right now |
| `orders` | What the customer has bought |
| `customers` | Who is buying (accounts, wishlist) |
| `payment` | How the customer pays |
| `interfaces` | Behaviour contracts (`Discountable`, `Taxable`) |
| `exceptions` | Clear, specific error types |
| `utils` | Constants, file loading, input and display helpers |
| `ui` | Menus only: no business rules |

Why this split? **Each class has one job**, so a rule (for example, the shipping fee) can be changed in one place without touching the rest.

---

## 4. How It Works (Step by Step)

### When the program starts
1. `Main` chooses the catalog file (default `data/products.csv`).
2. `CatalogLoader` reads the file line by line; `ProductFactory` turns each line into the right product subclass.
3. `Main` creates the `CustomerManager` (with one demo customer) and the `OrderManager`.
4. `ConsoleMenu` starts and shows the welcome menu.

### When a customer checks out
1. The cart must not be empty (`EmptyCartException` otherwise).
2. Stock is checked again for every item (`OutOfStockException` otherwise).
3. The customer picks a payment method; the method validates itself (`PaymentFailedException` otherwise).
4. The payment returns a transaction ID.
5. An `Order` is created as a **snapshot** of the cart (items and totals are copied).
6. Purchased units are removed from stock.
7. The order is saved and the cart is emptied.

If any step fails, the steps after it do not run, so a failed payment never changes stock or loses the cart.

---

## 5. Screenshots

Screenshots of the running program are stored in `docs/screenshots/`:

| Screenshot | Shows |
|------------|-------|
| `01_login_and_menu.png` | Welcome menu and main menu |
| `02_product_list.png` | Product table with discounts |
| `03_product_details.png` | Category-specific product details |
| `04_cart.png` | Cart with tax and shipping breakdown |
| `05_checkout_success.png` | Order invoice after payment |
| `06_error_handling.png` | Out of stock, invalid UPI, COD limit |
| `07_wishlist_and_orders.png` | Wishlist and order history / cancellation |
| `08_tests_passing.png` | Test runner result: 90 passed, 0 failed |

Full text transcripts of two complete runs are also included: `docs/sample_run_happy_path.txt` and `docs/sample_run_error_cases.txt`.

---

## 6. Technical Details

- **Data structures:** `LinkedHashMap` (catalog and cart, fast lookup and stable order), `ArrayList` (orders, wishlist), `LinkedHashSet` (distinct categories), `Optional` (safe "not found" results).
- **OOP concepts:** abstract class, inheritance, method overriding with `@Override`, runtime polymorphism, interfaces with a `default` method, static counters, encapsulation, composition (`Customer` has a cart and a wishlist).
- **Design patterns used:** Template Method (`Product.displayInfo`, `PaymentMethod.pay`), Factory (`ProductFactory`).
- **Money:** amounts are rounded to two decimals at each calculation step.
- **Security habit:** the card number is checked and then discarded; only the last 4 digits are kept.

More detail is in [`docs/DOCUMENTATION.md`](docs/DOCUMENTATION.md).

---

## 7. Testing

Run the automated tests:
```bash
java -Dfile.encoding=UTF-8 -cp out com.ecommerce.TestRunner
```
Result: **90 passed, 0 failed.** See [`docs/TESTING.md`](docs/TESTING.md) for the test cases and `docs/test_results.txt` for the full output.

(The tests are compiled together with the program: use `find src tests -name "*.java"` in the compile command, or just use the run scripts.)

---

## 8. Documentation Index

| Document | Content |
|----------|---------|
| [`docs/DOCUMENTATION.md`](docs/DOCUMENTATION.md) | Architecture, every class, algorithms explained step by step, design decisions |
| [`docs/UML_DIAGRAMS.md`](docs/UML_DIAGRAMS.md) | UML class diagram, inheritance hierarchy, package diagram, checkout sequence |
| [`docs/INHERITANCE_AND_POLYMORPHISM.md`](docs/INHERITANCE_AND_POLYMORPHISM.md) | Each OOP concept with the exact code that demonstrates it |
| [`docs/TESTING.md`](docs/TESTING.md) | Test plan, test cases, validation and results |

---

## 9. Possible Future Improvements
- Save customers and orders to files so they survive a restart
- Admin menu to add products and update stock
- Coupon codes and category-wide sales
- A graphical (JavaFX) or web front end on top of the same classes

---

## Author
Second-year student, Java Internship Program, Developer Arena. Week 5 project: Advanced OOP.
