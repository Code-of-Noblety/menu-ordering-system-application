package com.cafe.menuordering.widgets;

import com.cafe.menuordering.Main;
import com.cafe.menuordering.data.CustomerOrder;
import com.cafe.menuordering.screens.CustomerFormController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;

public final class CustomerDialog {

    private CustomerDialog() {
    }

    // Returns true when the customer details were saved on the order.
    public static boolean show(Main app, CustomerOrder order) {
        FXMLLoader loader = ViewLoader.load("CustomerForm");
        Parent content = loader.getRoot();
        CustomerFormController controller = loader.getController();
        controller.init(order);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(app.getWindow());
        dialog.setTitle("Customer details");
        DialogPane pane = dialog.getDialogPane();
        pane.getStylesheets().add(app.getStylesheetUrl());
        pane.setContent(content);

        ButtonType nextType = new ButtonType("Continue to payment", ButtonBar.ButtonData.OK_DONE);
        pane.getButtonTypes().addAll(ButtonType.CANCEL, nextType);

        Button nextButton = (Button) pane.lookupButton(nextType);
        nextButton.getStyleClass().add("button-dark");
        nextButton.disableProperty().bind(controller.formValidProperty().not());
        ((Button) pane.lookupButton(ButtonType.CANCEL)).getStyleClass().add("button-outline");

        boolean confirmed = dialog.showAndWait().filter(type -> type == nextType).isPresent();
        if (confirmed) {
            order.setCustomer(controller.getInfo());
        }
        return confirmed;
    }
}
