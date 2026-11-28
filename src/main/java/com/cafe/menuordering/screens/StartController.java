package com.cafe.menuordering.screens;

import com.cafe.menuordering.Main;
import com.cafe.menuordering.widgets.Icons;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.StackPane;

public class StartController {

    private static final String STAFF_PIN = "1234";

    @FXML private StackPane logo;
    @FXML private StackPane kioskIcon;
    @FXML private StackPane staffIcon;
    @FXML private PasswordField pinField;
    @FXML private Label error;

    private final Main app = Main.instance();

    @FXML
    private void initialize() {
        logo.getChildren().setAll(Icons.create("cup", 28, Icons.WHITE));
        kioskIcon.getChildren().setAll(Icons.create("bag", 30, Icons.BLUE));
        staffIcon.getChildren().setAll(Icons.create("user", 30, Icons.VIOLET));

        pinField.setTextFormatter(new TextFormatter<String>(change -> {
            if (change.getControlNewText().matches("\\d{0,4}")) {
                return change;
            }
            return null;
        }));
    }

    @FXML
    private void onStartKiosk() {
        app.getCashRegister().startNewOrder();
        app.showKiosk();
    }

    @FXML
    private void onStaffLogin() {
        if (STAFF_PIN.equals(pinField.getText())) {
            app.getCashRegister().startNewOrder();
            app.showCashier();
        } else {
            error.setText("Incorrect PIN. Try again.");
            pinField.clear();
        }
    }
}
