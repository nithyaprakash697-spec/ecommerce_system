# UML Diagrams

All diagrams are written in [Mermaid](https://mermaid.js.org/), so they **render automatically on GitHub**. To get an image file for a report or slide, paste a diagram's code into <https://mermaid.live> and export it as PNG or SVG (save it in `docs/images/`).

**How to read the arrows**

| Symbol | Meaning |
|--------|---------|
| `A <\|-- B` | B **extends** A (inheritance) |
| `A <\|.. B` | B **implements** interface A |
| `A *-- B` | A **owns** B (composition) |
| `A o-- B` | A **has** B (aggregation) |
| `A --> B` | A **uses / refers to** B (association) |
| `A ..> B` | A **depends on** B (temporary use) |

---

## 1. Inheritance Hierarchy (Overview)

```mermaid
classDiagram
    direction TB
    class Discountable {
        <<interface>>
    }
    class Taxable {
        <<interface>>
    }
    class Product {
        <<abstract>>
    }
    class ElectronicsProduct
    class ClothingProduct
    class BookProduct
    Discountable <|.. Product
    Taxable <|.. Product
    Product <|-- ElectronicsProduct
    Product <|-- ClothingProduct
    Product <|-- BookProduct

    class PaymentMethod {
        <<abstract>>
    }
    class UpiPayment
    class CardPayment
    class CashOnDelivery
    PaymentMethod <|-- UpiPayment
    PaymentMethod <|-- CardPayment
    PaymentMethod <|-- CashOnDelivery

    class EcommerceException
    class OutOfStockException
    class ProductNotFoundException
    class EmptyCartException
    class PaymentFailedException
    class InvalidDataException
    EcommerceException <|-- OutOfStockException
    EcommerceException <|-- ProductNotFoundException
    EcommerceException <|-- EmptyCartException
    EcommerceException <|-- PaymentFailedException
    EcommerceException <|-- InvalidDataException
```

**Is-a checks:** an `ElectronicsProduct` *is a* `Product`; a `UpiPayment` *is a* `PaymentMethod`; an `OutOfStockException` *is an* `EcommerceException`.

---

## 2. Product Hierarchy in Detail

```mermaid
classDiagram
    class Discountable {
        <<interface>>
        +calculateDiscount() double
    }
    class Taxable {
        <<interface>>
        +getTaxRate() double
        +calculateTax(double taxableAmount) double
    }
    class Product {
        <<abstract>>
        -int totalProductsCreated$
        -String id
        -String name
        -double price
        -String description
        -int stockQuantity
        +getCategoryName()* String
        #displayCategoryDetails()* void
        +getFinalPrice() double
        +getTaxAmount() double
        +hasEnoughStock(int quantity) boolean
        +reduceStock(int quantity) void
        +increaseStock(int quantity) void
        +displayInfo() void
        +getTotalProductsCreated()$ int
    }
    class ElectronicsProduct {
        -double DISCOUNT_RATE$
        -double TAX_RATE$
        -String brand
        -int warrantyMonths
        +calculateDiscount() double
        +getTaxRate() double
        +getCategoryName() String
        #displayCategoryDetails() void
    }
    class ClothingProduct {
        -double DISCOUNT_RATE$
        -double TAX_RATE$
        -String size
        -String color
        -String material
        +calculateDiscount() double
        +getTaxRate() double
        +getCategoryName() String
        #displayCategoryDetails() void
    }
    class BookProduct {
        -double DISCOUNT_RATE$
        -double TAX_RATE$
        -String author
        -String isbn
        -int pageCount
        -String genre
        +calculateDiscount() double
        +getTaxRate() double
        +getCategoryName() String
        #displayCategoryDetails() void
    }
    class ProductFactory {
        +createFromCsvLine(String csvLine)$ Product
    }
    class ProductCatalog {
        -Map productsById
        +addProduct(Product product) void
        +findById(String productId) Product
        +searchByName(String keyword) List
        +getProductsByCategory(String categoryName) List
        +getCategoryNames() List
        +getAllProducts() List
    }
    Discountable <|.. Product
    Taxable <|.. Product
    Product <|-- ElectronicsProduct
    Product <|-- ClothingProduct
    Product <|-- BookProduct
    ProductFactory ..> Product : creates
    ProductCatalog o-- Product : stores many
```

---

## 3. Shopping, Orders and Customers

```mermaid
classDiagram
    class Customer {
        -int nextCustomerNumber$
        -String customerId
        -String name
        -String email
        -String phone
        -String address
        +getCart() ShoppingCart
        +getWishlist() Wishlist
        +displayProfile() void
    }
    class CustomerManager {
        +registerCustomer(String name, String email, String phone, String address) Customer
        +findByEmail(String email) Optional
        +findById(String customerId) Optional
    }
    class Wishlist {
        +add(Product product) boolean
        +remove(String productId) boolean
        +contains(String productId) boolean
        +display() void
    }
    class ShoppingCart {
        +addItem(Product product, int quantity) void
        +removeItem(String productId) boolean
        +updateQuantity(String productId, int newQuantity) void
        +clear() void
        +getSubtotal() double
        +getTotalTax() double
        +getShippingFee() double
        +getGrandTotal() double
        +displayCart() void
    }
    class CartItem {
        -int quantity
        +getLineTotal() double
        +getLineTax() double
    }
    class Order {
        -int nextOrderNumber$
        -String orderId
        -LocalDateTime orderDate
        -double subtotal
        -double taxAmount
        -double shippingFee
        -double totalAmount
        -String transactionId
        -OrderStatus status
        +displayOrder() void
        +getSummaryLine() String
    }
    class OrderStatus {
        <<enumeration>>
        CONFIRMED
        SHIPPED
        DELIVERED
        CANCELLED
        +canBeCancelled() boolean
        +next() OrderStatus
    }
    class OrderManager {
        +placeOrder(Customer customer, PaymentMethod paymentMethod) Order
        +cancelOrder(Order order) boolean
        +advanceStatus(Order order) void
        +findOrderForCustomer(String orderId, String customerId) Optional
        +getOrdersForCustomer(String customerId) List
    }
    class Product {
        <<abstract>>
    }
    class PaymentMethod {
        <<abstract>>
        -int nextTransactionNumber$
        #validate(double amount)* void
        +getMaskedDetails()* String
        +pay(double amount) String
    }

    Customer *-- ShoppingCart : owns one
    Customer *-- Wishlist : owns one
    CustomerManager o-- Customer : manages many
    ShoppingCart o-- CartItem : holds many
    CartItem --> Product : refers to
    Wishlist o-- Product : saves many
    Order o-- CartItem : copies of items
    Order --> OrderStatus : has status
    OrderManager o-- Order : stores many
    OrderManager ..> PaymentMethod : takes payment
    OrderManager ..> Customer : checks out
```

---

## 4. Payment Hierarchy in Detail

```mermaid
classDiagram
    class PaymentMethod {
        <<abstract>>
        -int nextTransactionNumber$
        -String methodName
        #validate(double amount)* void
        +getMaskedDetails()* String
        +pay(double amount) String
        +getMethodName() String
    }
    class UpiPayment {
        -String upiId
        #validate(double amount) void
        +getMaskedDetails() String
    }
    class CardPayment {
        -String cardHolderName
        -String lastFourDigits
        -boolean isCardNumberValid
        #validate(double amount) void
        +getMaskedDetails() String
    }
    class CashOnDelivery {
        #validate(double amount) void
        +getMaskedDetails() String
    }
    PaymentMethod <|-- UpiPayment
    PaymentMethod <|-- CardPayment
    PaymentMethod <|-- CashOnDelivery
```

---

## 5. Package Diagram (Dependencies)

An arrow means "uses". Lower packages never depend on `ui`.

```mermaid
flowchart TD
    Main["Main (com.ecommerce)"] --> ui
    Main --> utils
    ui --> orders
    ui --> customers
    ui --> cart
    ui --> payment
    ui --> products
    orders --> cart
    orders --> customers
    orders --> payment
    customers --> cart
    cart --> products
    utils --> products
    products --> interfaces
    products --> exceptions
    cart --> exceptions
    orders --> exceptions
    payment --> exceptions
    customers --> exceptions
    ui --> exceptions
```

---

## 6. Sequence Diagram: Checkout

```mermaid
sequenceDiagram
    actor Customer as Customer (user)
    participant Menu as ConsoleMenu
    participant OM as OrderManager
    participant Cart as ShoppingCart
    participant Pay as PaymentMethod
    participant Prod as Product
    participant Ord as Order

    Customer->>Menu: choose "Checkout" and a payment method
    Menu->>OM: placeOrder(customer, paymentMethod)
    OM->>Cart: isEmpty()
    Cart-->>OM: false
    loop each cart item
        OM->>Prod: hasEnoughStock(quantity)
        Prod-->>OM: true
    end
    OM->>Cart: getGrandTotal()
    Cart-->>OM: amount
    OM->>Pay: pay(amount)
    Note over Pay: validate() differs for UPI, Card, COD
    Pay-->>OM: transactionId
    OM->>Ord: new Order(customer, cart, payment, transactionId)
    loop each cart item
        OM->>Prod: reduceStock(quantity)
    end
    OM->>Cart: clear()
    OM-->>Menu: order
    Menu->>Ord: displayOrder()
    Menu-->>Customer: invoice and "ORDER CONFIRMED"
```

**If `pay()` throws `PaymentFailedException`:** the flow stops at the payment step. No order is created, no stock is reduced and the cart is kept.

---

## 7. Polymorphism at Work: Adding to Cart and Pricing

```mermaid
sequenceDiagram
    participant Cart as ShoppingCart
    participant P as Product reference
    participant E as ElectronicsProduct
    participant C as ClothingProduct
    participant B as BookProduct

    Note over Cart,P: The cart only knows the type "Product"
    Cart->>P: getFinalPrice()
    alt object is ElectronicsProduct
        P->>E: calculateDiscount() returns 10%
    else object is ClothingProduct
        P->>C: calculateDiscount() returns 15%
    else object is BookProduct
        P->>B: calculateDiscount() returns 10%
    end
    P-->>Cart: price after discount
```

---

## 8. Order Status Flow

```mermaid
stateDiagram-v2
    [*] --> CONFIRMED : payment accepted
    CONFIRMED --> SHIPPED : advance
    SHIPPED --> DELIVERED : advance
    CONFIRMED --> CANCELLED : cancel (stock restored)
    DELIVERED --> [*]
    CANCELLED --> [*]
```

Only a `CONFIRMED` order can be cancelled.

---

## 9. Project Folder Structure (Text Diagram)

```
com.ecommerce
├── Main
├── products     Product ◄── ElectronicsProduct, ClothingProduct, BookProduct
│                ProductFactory, ProductCatalog
├── cart         CartItem, ShoppingCart
├── orders       Order, OrderStatus, OrderManager
├── customers    Customer, CustomerManager, Wishlist
├── payment      PaymentMethod ◄── UpiPayment, CardPayment, CashOnDelivery
├── interfaces   Discountable, Taxable
├── exceptions   EcommerceException ◄── 5 specific exceptions
├── utils        AppConstants, CatalogLoader, DisplayHelper, InputReader
└── ui           ConsoleMenu
```
