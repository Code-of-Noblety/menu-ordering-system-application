package com.cafe.menuordering.widgets;

import com.cafe.menuordering.Main;
import com.cafe.menuordering.data.CustomerOrder;
import com.cafe.menuordering.screens.PaymentController;
import java.util.Optional;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;

public final class PaymentDialog {

    private PaymentDialog() {
    }

    public static Optional<CustomerOrder> show(Main app, CustomerOrder order) {
        FXMLLoader loader = ViewLoader.load("PaymentDialog");
        Parent content = loader.getRoot();
        PaymentController controller = loader.getController();
        controller.init(order);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(app.getWindow());
        dialog.setTitle("Payment");
        DialogPane pane = dialog.getDialogPane();
        pane.getStylesheets().add(app.getStylesheetUrl());
        pane.setContent(content);

        ButtonType confirmType = new ButtonType("Confirm payment", ButtonBar.ButtonData.OK_DONE);
        pane.getButtonTypes().addAll(ButtonType.CANCEL, confirmType);

        Button confirmButton = (Button) pane.lookupButton(confirmType);
        confirmButton.getStyleClass().add("button-dark");
        confirmButton.disableProperty().bind(controller.amountValidProperty().not());

        Button cancelButton = (Button) pane.lookupButton(ButtonType.CANCEL);
        cancelButton.getStyleClass().add("button-outline");

        Optional<ButtonType> result = dialog.showAndWait();
        boolean confirmed = result.isPresent() && result.get() == confirmType;

        if (confirmed && controller.getCashGiven() != null) {
            try {
                double cash = controller.getCashGiven();
                String method = controller.getMethod();
                app.getCashRegister().takePayment(order, cash, method);
                return Optional.of(order);
            } catch (RuntimeException ex) {
                UiHelper.showInfo(app, "Payment failed", ex.getMessage());
            }
        }
        return Optional.empty();
    }
}
