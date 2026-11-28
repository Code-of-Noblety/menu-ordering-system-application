package com.cafe.menuordering.screens;

import com.cafe.menuordering.Main;
import com.cafe.menuordering.data.CustomerOrder;
import com.cafe.menuordering.data.Product;
import com.cafe.menuordering.tools.PesoFormat;
import com.cafe.menuordering.widgets.Icons;
import com.cafe.menuordering.widgets.CheckoutFlow;
import com.cafe.menuordering.widgets.MenuGrid;
import com.cafe.menuordering.widgets.ViewLoader;
import com.cafe.menuordering.widgets.UiHelper;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.InputEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class KioskController {

    @FXML private BorderPane root;
    @FXML private StackPane logo;
    @FXML private StackPane bagIcon;
    @FXML private StackPane menuHolder;
    @FXML private VBox categoryBarHolder;
    @FXML private ToggleGroup service;
    @FXML private Label itemCountLabel;
    @FXML private Label totalLabel;

    private final Main app = Main.instance();
    private final PauseTransition idleTimer = new PauseTransition(Duration.seconds(60));

    private boolean payClicked;

    @FXML
    private void initialize() {
        logo.getChildren().setAll(Icons.create("cup", 22, Icons.WHITE));
        bagIcon.getChildren().setAll(Icons.create("bag", 24, Icons.INK));
        app.getCashRegister().getActiveOrder().setDineMode("Dine in");

        service.selectedToggleProperty().addListener((observable, oldChoice, newChoice) -> {
            onServiceChanged(oldChoice, newChoice);
        });

        MenuGrid grid = new MenuGrid(app, true, this::addToOrder);
        categoryBarHolder.getChildren().add(grid.buildCategoryBar(true));
        menuHolder.getChildren().add(grid.getView());
        updateOrderBar();

        setupIdleTimer();
    }

    private void onServiceChanged(Toggle oldChoice, Toggle newChoice) {
        if (newChoice == null) {
            if (oldChoice != null) {
                oldChoice.setSelected(true);
            }
        } else {
            String mode = ((ToggleButton) newChoice).getText();
            app.getCashRegister().getActiveOrder().setDineMode(mode);
        }
    }

    private void setupIdleTimer() {
        idleTimer.setOnFinished(e -> {
            if (root.getScene() == null) {
                return;
            }
            app.getCashRegister().startNewOrder();
            app.showStart();
        });

        root.addEventFilter(InputEvent.ANY, e -> idleTimer.playFromStart());
        idleTimer.play();
    }

    private void addToOrder(Product item) {
        try {
            app.getCashRegister().getActiveOrder().addLine(item);
            updateOrderBar();
        } catch (IllegalStateException ex) {

            UiHelper.showInfo(app, "Out of stock", ex.getMessage());
        }
    }

    private void updateOrderBar() {
        CustomerOrder order = app.getCashRegister().getActiveOrder();
        int count = order.getUnitCount();
        if (count == 1) {
            itemCountLabel.setText(count + " item");
        } else {
            itemCountLabel.setText(count + " items");
        }
        totalLabel.setText(PesoFormat.format(order.getGrandTotal()));
    }

    @FXML
    private void onCancelOrder() {
        if (UiHelper.confirm(app, "Cancel this order?", "All items will be removed.")) {
            app.getCashRegister().startNewOrder();
            app.showStart();
        }
    }

    @FXML
    private void onViewCart() {
        CustomerOrder order = app.getCashRegister().getActiveOrder();
        if (order.getItems().isEmpty()) {
            UiHelper.showInfo(app, "Your order is empty", "Tap an item to add it first.");
            return;
        }
        idleTimer.stop();

        FXMLLoader loader = ViewLoader.load("CartPanel");
        Region panel = loader.getRoot();
        CartController cart = loader.getController();
        panel.setMinWidth(420);
        panel.setMaxWidth(420);
        panel.setPrefSize(420, 540);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(app.getWindow());
        dialog.setTitle("Your order");
        dialog.getDialogPane().getStylesheets().add(app.getStylesheetUrl());
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        Button closeButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.CLOSE);
        closeButton.getStyleClass().add("button-outline");
        dialog.getDialogPane().setContent(panel);

        payClicked = false;
        cart.configure("Pay", () -> {
            payClicked = true;
            dialog.setResult(ButtonType.CLOSE);
            dialog.close();
        }, this::updateOrderBar);
        dialog.showAndWait();

        updateOrderBar();
        if (payClicked) {
            CheckoutFlow.run(app, app::showStart);
        }
        if (root.getScene() != null) {
            idleTimer.playFromStart();
        }
    }
}
