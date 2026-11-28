package com.cafe.menuordering.screens;

import com.cafe.menuordering.Main;
import com.cafe.menuordering.data.Product;
import com.cafe.menuordering.widgets.Icons;
import com.cafe.menuordering.widgets.CheckoutFlow;
import com.cafe.menuordering.widgets.MenuGrid;
import com.cafe.menuordering.widgets.UiHelper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class CashierController {

    @FXML private SidebarController sidebarController;
    @FXML private CartController cartController;

    @FXML private Label ticketLabel;
    @FXML private StackPane searchIcon;
    @FXML private TextField searchField;
    @FXML private VBox menuHolder;

    private final Main app = Main.instance();

    @FXML
    private void initialize() {
        sidebarController.highlightTab("Orders");
        searchIcon.getChildren().setAll(Icons.create("search", 16, Icons.LIGHT_GREY));

        String ticket = app.getCashRegister().getActiveOrder().getTicketLabel();
        ticketLabel.setText("Queue no. " + ticket + "  ·  Cashier");

        cartController.configure("Charge", () -> CheckoutFlow.run(app, app::showCashier), null);

        MenuGrid grid = new MenuGrid(app, false, this::addToCart);
        menuHolder.getChildren().addAll(grid.buildCategoryBar(false), grid.getView());
        VBox.setVgrow(grid.getView(), Priority.ALWAYS);

        searchField.textProperty().addListener((observable, oldText, newText) -> {
            grid.setSearchText(newText);
        });
    }

    private void addToCart(Product item) {
        try {
            app.getCashRegister().getActiveOrder().addLine(item);
            cartController.refresh();
        } catch (IllegalStateException ex) {

            UiHelper.showInfo(app, "Out of stock", ex.getMessage());
        }
    }
}
