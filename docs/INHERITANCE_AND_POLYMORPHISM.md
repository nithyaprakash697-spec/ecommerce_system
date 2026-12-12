# Inheritance, Polymorphism and Other OOP Concepts: With Code

This document shows **each Week 5 concept** with the exact code from this project that demonstrates it, and explains in plain words what is happening and why.

---

## 1. Inheritance and the "is-a" relationship

**Idea:** a child class automatically receives the fields and methods of its parent, so shared code is written only once.

```java
public abstract class Product implements Discountable, Taxable { ... }

public class ElectronicsProduct extends Product { ... }
public class ClothingProduct    extends Product { ... }
public class BookProduct        extends Product { ... }
```

**What is inherited?** All three subclasses get `getId()`, `getName()`, `getFinalPrice()`, `reduceStock()`, `displayInfo()` and the other shared members without rewriting them.

**The `super` keyword** passes the shared values up to the parent constructor:

```java
public ElectronicsProduct(String id, String name, double price, String description,
                          int stockQuantity, String brand, int warrantyMonths) {
    super(id, name, price, description, stockQuantity);   // parent sets the shared fields
    this.brand = brand;                                    // child sets its own fields
    this.warrantyMonths = warrantyMonths;
}
```

**Is-a vs has-a**

| Relationship | Example | Test sentence |
|--------------|---------|---------------|
| is-a (inheritance) | `ClothingProduct` and `Product` | "A clothing product *is a* product": true |
| has-a (composition) | `Customer` and `ShoppingCart` | "A customer *has a* cart": true |
| has-a (association) | `CartItem` and `Product` | "A cart item *has a* product": true |

If "is-a" sounds wrong (a customer is-a cart? no), use composition, not inheritance.

---

## 2. Abstract classes and abstract methods

**Idea:** an abstract class is a *partly finished* class. It cannot be created with `new`, and it can contain methods with no body that every child must supply.

```java
public abstract class Product implements Discountable, Taxable {
    public abstract String getCategoryName();            // no body: children must write it
    protected abstract void displayCategoryDetails();    // no body: children must write it
    // calculateDiscount() and getTaxRate() are also required (from the interfaces)

    public double getFinalPrice() {                      // concrete: shared by all children
        return roundToTwoDecimals(price - calculateDiscount());
    }
}
```

**Why abstract here?** There is no such thing as a plain "product": every item is Electronics, Clothing or a Book. Making `Product` abstract:
1. Prevents `new Product(...)`: the compiler gives an error.
2. Forces every new category to define its discount, tax rate and details, so nobody forgets.

**Second example:** `PaymentMethod` is abstract. There is no "generic payment"; it is UPI, card or cash.

| | Abstract method | Concrete method |
|---|----------------|-----------------|
| Has a body? | No | Yes |
| Child must write it? | Yes | No (may override) |
| Example | `getCategoryName()` | `getFinalPrice()` |

---

## 3. Method overriding

**Idea:** a child class replaces the parent's (or interface's) method with its own version. The signature must be identical. `@Override` makes the compiler check this.

```java
// ElectronicsProduct
@Override
public double calculateDiscount() {
    return roundToTwoDecimals(getPrice() * 0.10);   // 10%
}

// ClothingProduct
@Override
public double calculateDiscount() {
    return roundToTwoDecimals(getPrice() * 0.15);   // 15%
}

// BookProduct
@Override
public double calculateDiscount() {
    return roundToTwoDecimals(getPrice() * 0.10);   // 10%
}
```

**Why use `@Override`?** If you mistype the name (`calculateDiscout`), the compiler reports an error immediately. Without it, Java would silently create a new, unrelated method.

**Overriding vs overloading**

| | Overriding | Overloading |
|---|-----------|-------------|
| Where | Child class | Same class |
| Signature | Same | Different parameters |
| Decided | At run time | At compile time |
| In this project | `calculateDiscount()` in each product | (not needed here) |

---

## 4. Runtime polymorphism

**Idea:** one variable of the parent type can hold any child object, and the method that actually runs is chosen by the **real object**, not by the variable's type.

```java
Product item = new ClothingProduct("C001", "Cotton T-Shirt", 1200, "...", 100, "M", "Blue", "Cotton");
item.calculateDiscount();   // runs ClothingProduct's version: 180.00
```

**Polymorphism in the real project:** `ShoppingCart` never asks "is this electronics or clothing?":

```java
// CartItem.java
public double getLineTotal() {
    return product.getFinalPrice() * quantity;   // product may be any category
}
```

| Product in the cart | `getFinalPrice()` uses | Result for price ₹1000 |
|---------------------|------------------------|------------------------|
| `ElectronicsProduct` | 10% discount | ₹900.00 |
| `ClothingProduct` | 15% discount | ₹850.00 |
| `BookProduct` | 10% discount | ₹900.00 |

**A mixed list, one loop:**

```java
List<Product> products = Arrays.asList(phone, shirt, book);
for (Product product : products) {
    System.out.println(product.getCategoryName());   // Electronics, Clothing, Books
}
```

**Benefit:** adding a new category (for example `FurnitureProduct`) requires **no change** to the cart, catalog, order or menu code.

### Compile-time vs runtime polymorphism

| | Compile-time (static) | Runtime (dynamic) |
|---|----------------------|-------------------|
| Mechanism | Method overloading | Method overriding |
| Chosen when | Compiling, by parameter types | Running, by the real object's class |
| Needs inheritance? | No | Yes |
| In this project | n/a | `calculateDiscount()`, `getTaxRate()`, `validate()`, `displayCategoryDetails()` |

---

## 5. Interfaces and implementation

**Idea:** an interface is a *contract*: a list of abilities a class promises to provide. A class can implement many interfaces (but extend only one class).

```java
public interface Discountable {
    double calculateDiscount();
}

public interface Taxable {
    double getTaxRate();

    default double calculateTax(double taxableAmount) {   // default method: ready-made behaviour
        return taxableAmount * getTaxRate();
    }
}

public abstract class Product implements Discountable, Taxable { ... }
```

**Why interfaces *and* an abstract class?**

| | Abstract class (`Product`) | Interface (`Discountable`, `Taxable`) |
|---|---------------------------|----------------------------------------|
| Models | What something **is** | What something **can do** |
| Holds fields (state) | Yes | No (constants only) |
| Multiple per class | No (one parent) | Yes |
| Use when | Classes share code and data | Unrelated classes share a behaviour |

`Discountable` and `Taxable` could also be given to non-product things later (for example a "service fee"), which would not be possible if the rules lived only in `Product`.

**Default method:** `calculateTax()` is written once in `Taxable` and inherited by every implementer. Each product only supplies its own `getTaxRate()`.

---

## 6. Static vs instance members

**Idea:** *instance* members belong to each object; *static* members belong to the class and are shared by all objects.

| Static member | Class | Purpose |
|---------------|-------|---------|
| `totalProductsCreated` and `getTotalProductsCreated()` | `Product` | Counts every product ever created |
| `nextOrderNumber` | `Order` | Gives IDs `ORD1000`, `ORD1001`, ... |
| `nextCustomerNumber` | `Customer` | Gives IDs `CUST101`, `CUST102`, ... |
| `nextTransactionNumber` | `PaymentMethod` | Gives IDs `TXN5000`, `TXN5001`, ... |
| `SHIPPING_FEE`, `FREE_SHIPPING_THRESHOLD`, ... | `AppConstants` | Fixed values (`static final`) |
| `DISCOUNT_RATE`, `TAX_RATE` | each product subclass | Category rules |
| `createFromCsvLine(...)` | `ProductFactory` | Static method: no object needed |

```java
public abstract class Product {
    private static int totalProductsCreated = 0;   // one copy shared by ALL products
    private final String id;                       // each product has its own id

    protected Product(...) {
        ...
        totalProductsCreated++;                    // every new product increases the shared counter
    }
}
```

| | Static | Instance |
|---|--------|----------|
| Belongs to | The class | One object |
| Number of copies | One | One per object |
| Called with | `Product.getTotalProductsCreated()` | `product.getName()` |
| Can use `this`? | No | Yes |

---

## 7. Encapsulation

**Idea:** hide the data (`private`) and allow access only through methods that can check the values.

```java
private double price;                       // cannot be changed directly from outside

public void setPrice(double newPrice) {
    if (newPrice <= 0) {
        throw new IllegalArgumentException("Price must be greater than zero.");
    }
    this.price = newPrice;
}
```

Because `price` is private, no code anywhere can set a negative price. Subclasses read it with `getPrice()` instead of touching the field.

---

## 8. Template Method pattern (inheritance used cleverly)

**Idea:** the parent method defines the *fixed sequence* of a process; children fill in the changing steps.

```java
// Product.java
public final void displayInfo() {
    System.out.println("ID: " + id);                // 1. common lines
    ...
    displayCategoryDetails();                       // 2. child's own lines (polymorphic call)
    DisplayHelper.printDivider();                   // 3. common ending
}
```

`displayInfo()` is `final`, so no subclass can break the order. Each subclass only writes `displayCategoryDetails()`.

The same idea is used in `PaymentMethod.pay()`: check amount → `validate()` (child decides) → issue transaction ID.

---

## 9. Packages and imports

**Idea:** packages group related classes, prevent name clashes and control what is visible.

```java
package com.ecommerce.cart;                          // this file lives in src/com/ecommerce/cart/

import com.ecommerce.products.Product;               // use a class from another package
import com.ecommerce.exceptions.OutOfStockException;
```

| Package | Contains |
|---------|----------|
| `products` | Product hierarchy, factory, catalog |
| `cart` | Cart and cart items |
| `orders` | Orders and order management |
| `customers` | Customers and wishlist |
| `payment` | Payment hierarchy |
| `interfaces` | Behaviour contracts |
| `exceptions` | Error types |
| `utils` | Shared helpers |
| `ui` | Console menu |

**Access modifiers used**

| Modifier | Visible to | Example |
|----------|-----------|---------|
| `private` | Same class only | `Product.price` |
| `protected` | Subclasses and same package | `Product.displayCategoryDetails()`, `PaymentMethod.validate()` |
| `public` | Everyone | `Product.getFinalPrice()` |

---

## 10. Summary: Which concept appears where

| Concept | Main example | File |
|---------|--------------|------|
| Inheritance | Three product types extend `Product` | `products/*.java` |
| Abstract class | `Product`, `PaymentMethod` | `products/Product.java`, `payment/PaymentMethod.java` |
| Abstract methods | `getCategoryName()`, `validate()` | same |
| Overriding | `calculateDiscount()` in each subclass | `products/*Product.java` |
| Polymorphism | Cart totals for mixed products; `pay()` for any method | `cart/CartItem.java`, `orders/OrderManager.java` |
| Interfaces | `Discountable`, `Taxable` | `interfaces/*.java` |
| Default method | `Taxable.calculateTax` | `interfaces/Taxable.java` |
| Static members | ID counters, constants | `Product`, `Order`, `Customer`, `AppConstants` |
| Encapsulation | Private fields with validated setters | all domain classes |
| Composition | `Customer` has a cart and a wishlist | `customers/Customer.java` |
| Template Method | `displayInfo()`, `pay()` | `Product`, `PaymentMethod` |
| Factory | `ProductFactory` | `products/ProductFactory.java` |
| Packages | 9 packages | `src/com/ecommerce/` |

---

## 11. Practice Questions

1. Why does `new Product(...)` not compile? *(Product is abstract.)*
2. A `Product` variable holds a `BookProduct`. Which `calculateDiscount()` runs? *(The BookProduct version, decided at run time.)*
3. Why is `displayInfo()` marked `final`? *(So subclasses cannot change the order of the display steps.)*
4. Why can `Product` implement two interfaces but extend only one class? *(Java allows multiple interface implementation, single class inheritance.)*
5. What would you change to add a `ToyProduct`? *(Create the subclass, add a factory case and CSV rows; nothing else.)*
6. What is the difference between `private` and `protected`? *(protected is also visible to subclasses and the same package.)*
