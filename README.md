# PilaPOS: Café Ordering System

A desktop point-of-sale and self-order kiosk for a small café, built with **JavaFX** and **FXML**. One program covers the cashier counter, a customer kiosk, a menu editor and a daily sales report. Everything runs in memory, so there is no database to set up.

> Prices are in Philippine pesos (₱) and VAT is 12%.

## Features

| Area | What it does |
|---|---|
| **Menu catalog** | 17 sample items in four groups (Meals, Drinks, Desserts, Combos) with item code, price and availability. Staff can add or edit items and flip an item between *In stock* and *Sold out*. |
| **Cart and notes** | Add items, change quantities, remove lines, add a note such as "less ice", and pick *Dine in* or *Take out*. Sold-out items cannot be ordered. |
| **Billing and discounts** | Subtotal, then discount, then 12% VAT on the discounted amount, then grand total. Supports **Student / Senior 20%** and vouchers. |
| **Customer details** | Name, age, mobile number, optional email, and an ID number when a Student / Senior discount is used. Every field is validated before payment. |
| **Payment** | Cash, GCash or Card. The Confirm button stays disabled until the amount covers the total. Shows change and assigns a queue number. |
| **Receipt** | A 40-column text receipt with the customer name and a masked mobile number. It can be printed. |
| **Daily sales** | Revenue, number of orders, average sale, best sellers and a table of paid orders. |
| **Kiosk mode** | Large touch-friendly screen with its own checkout. It resets to the start screen after 60 seconds idle. |

### Customer validation rules

| Field | Rule |
|---|---|
| Name | Required, 2 to 50 characters, letters plus spaces, `.`, `'` and `-` |
| Age | Required, whole number, **12 to 120** (the minimum is `InputCheck.MIN_ORDER_AGE`) |
| Mobile | Required, `09XXXXXXXXX` or `+639XXXXXXXXX` (spaces and dashes are ignored) |
| Email | Optional, but it must look like an email if typed |
| ID number | Required only for the Student / Senior discount, 4 to 20 letters, digits or dashes |

## Demo logins and codes

| What | Value |
|---|---|
| Staff PIN | `1234` |
| Vouchers | `PROMO10` (10% off), `WELCOME15` (15% off), `SAVE50` (₱50 off) |

## Tech stack

- Java 17 or newer (developed and tested on newer JDKs)
- JavaFX 21 and FXML (screens can be edited in Scene Builder)
- Maven (with the shade plugin to build a single runnable jar)
- CSS for all styling (`style.css`)

## Getting started

### Run from source

You need a JDK (17 or newer) and Maven.

```bash
git clone <your-repo-url>
cd MenuOrderingSystem
mvn javafx:run
```

In NetBeans: open the project, then right-click it and choose **Run Maven → Goals…**, enter `javafx:run`.

### Build a runnable jar

```bash
mvn clean package
java -jar target/MenuOrderingSystem-1.0.jar
```

The jar includes JavaFX but only for the operating system you built it on. `Launcher` is the jar's entry class, because a JavaFX `Application` class cannot be the main class of a plain jar.

### Build a Windows .exe

Two options:

1. **jpackage** (on a Windows PC with JDK 17 or newer): build the jar, then run `package-windows.bat`. The app ends up in `dist\KioskPOS\KioskPOS.exe` with Java bundled.
2. **Launch4j** (works from Linux): build a Windows jar with `mvn -Djavafx.platform=win clean package`, then wrap it with Launch4j (Header type *GUI*, minimum JRE 17). The target PC needs Java 17 or newer.

## How to use

1. Start the app. The start screen offers **Customer kiosk** or **Staff / Cashier** (PIN).
2. Add items to the cart, press **Charge** (cashier) or **Review and pay** (kiosk).
3. Fill in the customer details. The Continue button enables when everything is valid.
4. Choose a payment method and enter the amount. The receipt appears after payment.
5. Staff can open **Menu** to add or edit items and toggle stock, and **Sales** for the daily report.

## Project structure

```
src/main/java/com/cafe/menuordering
├── Main.java, Launcher.java
├── data/       Product, FoodProduct, DrinkProduct, ComboDeal, Category,
│               DiscountRule, NoDiscount, PercentOff, PromoCode,
│               OrderLine, CustomerOrder, CustomerInfo
├── core/       CashRegister            (singleton: menu, active order, queue number, sales)
├── tools/      PesoFormat, InputCheck  (money formatting, input validation)
├── screens/    one controller per FXML screen
└── widgets/    MenuGrid, CheckoutFlow, dialogs, StockToggle, Icons, UiHelper, ViewLoader
src/main/resources
├── fxml/       StartView, CashierView, KioskView, AdminMenuView, DailySalesView,
│               Sidebar, CartPanel, CustomerForm, PaymentDialog, ReceiptWindow, ProductDialog
└── style.css
```

## OOP design

| Concept | Where |
|---|---|
| **Abstraction** | `Product` is abstract (`getKindName()`, `describe()`). `DiscountRule` is an interface. |
| **Inheritance** | `FoodProduct`, `DrinkProduct` and `ComboDeal` extend `Product`. |
| **Polymorphism** | `describe()` is overridden in each product class. `CustomerOrder` calls `DiscountRule.getDiscount()` without knowing which discount it holds. |
| **Encapsulation** | Private fields, read-only lists (`CustomerOrder.getItems()`), and rules inside the model (`addLine()` refuses sold-out items, `CashRegister.takePayment()` refuses missing customer details). |
| **Singleton** | `CashRegister.getInstance()` |
| **Strategy** | `DiscountRule` with `NoDiscount`, `PercentOff` and `PromoCode`. A new discount is a new class. |
| **Factory Method** | `Product.build(...)`, `PromoCode.fromCode(...)`, `CustomerInfo.of(...)` |
| **Observer** | `ListChangeListener` on the menu in `MenuGrid`, property bindings in `StockToggle` and the payment and customer forms |
| **MVC** | Model in `data` and `core`, views in `resources/fxml`, controllers in `screens` |

## Limitations

- **Nothing is saved.** Closing the app clears menu edits, orders and sales.
- The staff PIN and voucher codes are fixed in the code. There are no user accounts.
- The cashier and kiosk screens share one active order.
- Money uses `double` rounded to 2 decimals. A production system should use `BigDecimal`.
- Payment is only recorded (method, amount, change). There is no real card or e-wallet processing.
- Adding a new menu category requires a change in `Product.build()`.
- Mobile and ID numbers are checked for format only, not for whether they are real.


## License

Add a license before publishing, for example MIT, by creating a `LICENSE` file in the repo root.
