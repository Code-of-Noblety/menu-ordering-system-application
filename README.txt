Cafe Ordering System (cashier + customer kiosk) - JavaFX + FXML (Scene Builder)
=============================================================================
Open in NetBeans: File > Open Project > select this folder (Maven project).
Run: right-click project > Run Maven > Goals... > javafx:run   (save it as "Run JavaFX")

Staff PIN: 1234
Vouchers: PROMO10 (10% off), WELCOME15 (15% off), SAVE50 (P50 off)
Discount drop-down: Student / Senior 20%
VAT: 12%, added on top of the price after the discount

Packages (com.cafe.menuordering)
  data      Product (abstract) -> FoodProduct, DrinkProduct, ComboDeal
            DiscountRule (interface) -> NoDiscount, PercentOff, PromoCode
            Category (enum), CustomerOrder, OrderLine
  core      CashRegister (singleton: menu items, active order, queue number, paid orders)
  screens   one controller per FXML file
  widgets   MenuGrid, CheckoutFlow, PaymentDialog, ReceiptWindow, ProductDialog,
            Icons, StockToggle, UiHelper, ViewLoader
  tools     PesoFormat (peso formatting and rounding)

Screens (src/main/resources/fxml)
  StartView        customer kiosk or staff PIN
  KioskView        customer self-order (resets after 60 seconds without a touch)
  CashierView      staff point of sale (Sidebar + CartPanel)
  AdminMenuView    add / edit items, stock switch
  DailySalesView   revenue, orders, best sellers, paid orders
  Sidebar, CartPanel, PaymentDialog, ReceiptWindow, ProductDialog   (shared parts and dialogs)
  In NetBeans: right-click an .fxml > Open in Scene Builder.

Styling: src/main/resources/style.css
Note: the menu cards and icons are built in Java (MenuGrid, Icons), so Scene Builder
shows empty holders for them.
Note: everything is kept in memory. Closing the app clears orders and sales.
