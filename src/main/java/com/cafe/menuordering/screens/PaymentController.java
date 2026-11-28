package com.cafe.menuordering.screens;

import com.cafe.menuordering.data.CustomerOrder;
import com.cafe.menuordering.tools.PesoFormat;
import java.util.Locale;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;

public class PaymentController {

    @FXML private Label queueLabel;
    @FXML private Label amountDueLabel;
    @FXML private Label hintLabel;
    @FXML private Label changeLabel;
    @FXML private ToggleGroup paymentMethods;
    @FXML private ToggleButton cashButton;
    @FXML private TextField cashField;

    private final BooleanProperty amountValid = new SimpleBooleanProperty(false);
    private CustomerOrder order;
    private String exactText = "";

    public BooleanProperty amountValidProperty() {
        return amountValid;
    }

    public Double getCashGiven() {
        return parseAmount(cashField.getText());
    }

    public String getMethod() {
        ToggleButton selected = (ToggleButton) paymentMethods.getSelectedToggle();
        return selected.getText();
    }

    public void init(CustomerOrder order) {
        this.order = order;
        queueLabel.setText("Queue no. " + order.getTicketLabel());
        amountDueLabel.setText(PesoFormat.format(order.getGrandTotal()));
        exactText = String.format(Locale.US, "%.2f", order.getGrandTotal());

        paymentMethods.selectedToggleProperty().addListener((observable, oldChoice, newChoice) -> {
            onMethodChanged(oldChoice, newChoice);
        });
        cashField.textProperty().addListener((observable, oldText, newText) -> checkAmount());
        checkAmount();
    }

    private void onMethodChanged(Toggle oldChoice, Toggle newChoice) {
        if (newChoice == null) {

            if (oldChoice != null) {
                oldChoice.setSelected(true);
            }
            return;
        }
        String method = ((ToggleButton) newChoice).getText();
        if (!method.equals("Cash")) {
            cashField.setText(exactText);
        }
    }

    @FXML
    private void onQuickCash(ActionEvent e) {
        String text = ((Button) e.getSource()).getText();
        if (text.equals("Exact")) {
            cashField.setText(exactText);
        } else {
            cashField.setText(text.replace("₱", "").trim());
        }
    }

    private static Double parseAmount(String text) {
        try {
            String cleaned = text.replace(",", "").replace("₱", "").trim();
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void checkAmount() {
        double total = order.getGrandTotal();
        Double cash = parseAmount(cashField.getText());

        hintLabel.getStyleClass().setAll("label", "faint-text");
        hintLabel.setText("Amount must be at least the total due.");

        if (cash == null) {

            changeLabel.setText("—");
            if (!cashField.getText().isBlank()) {
                hintLabel.setText("Enter a valid amount.");
                hintLabel.getStyleClass().setAll("label", "error-text");
            }
            amountValid.set(false);
        } else if (cash + 0.001 < total) {

            changeLabel.setText("—");
            hintLabel.setText(
                    "Not enough: amount must be at least " + PesoFormat.format(total) + ".");
            hintLabel.getStyleClass().setAll("label", "error-text");
            amountValid.set(false);
        } else {
            changeLabel.setText(PesoFormat.format(PesoFormat.roundMoney(cash - total)));
            amountValid.set(true);
        }
    }
}
