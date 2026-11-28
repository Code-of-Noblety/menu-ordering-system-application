package com.cafe.menuordering.widgets;

import com.cafe.menuordering.Main;
import com.cafe.menuordering.data.Product;
import com.cafe.menuordering.screens.ItemFormController;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;

public final class ProductDialog {

    private ProductDialog() {
    }

    public static void show(Main app, Product editing) {
        FXMLLoader loader = ViewLoader.load("ProductDialog");
        Parent content = loader.getRoot();
        ItemFormController controller = loader.getController();
        controller.init(editing);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(app.getWindow());
        if (editing == null) {
            dialog.setTitle("Add item");
        } else {
            dialog.setTitle("Edit item");
        }
        DialogPane pane = dialog.getDialogPane();
        pane.getStylesheets().add(app.getStylesheetUrl());
        pane.setContent(content);

        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        pane.getButtonTypes().addAll(ButtonType.CANCEL, saveType);

        Button saveButton = (Button) pane.lookupButton(saveType);
        saveButton.getStyleClass().add("button-dark");
        Button cancelButton = (Button) pane.lookupButton(ButtonType.CANCEL);
        cancelButton.getStyleClass().add("button-outline");

        saveButton.addEventFilter(ActionEvent.ACTION, e -> {
            if (!controller.save()) {
                e.consume();
            }
        });

        dialog.showAndWait();
    }
}
