package com.cafe.menuordering.screens;

import com.cafe.menuordering.Main;
import com.cafe.menuordering.core.CashRegister;
import com.cafe.menuordering.data.Product;
import com.cafe.menuordering.data.Category;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class ItemFormController {

    @FXML private Label formTitle;
    @FXML private TextField code;
    @FXML private TextField name;
    @FXML private ComboBox<Category> category;
    @FXML private TextField price;
    @FXML private CheckBox available;
    @FXML private Label error;

    private Product editing;

    @FXML
    private void initialize() {
        category.getItems().addAll(Category.values());
        category.setValue(Category.MEALS);
    }

    public void init(Product editing) {
        this.editing = editing;
        if (editing == null) {
            return;
        }

        formTitle.setText("Edit item");
        code.setText(editing.getCode());
        code.setDisable(true);
        name.setText(editing.getName());
        category.setValue(editing.getCategory());
        category.setDisable(true);
        price.setText(String.valueOf(editing.getPrice()));
        available.setSelected(editing.isAvailable());
    }

    public boolean save() {
        String itemCode = code.getText().trim().toUpperCase();
        String itemName = name.getText().trim();

        double itemPrice;
        try {
            itemPrice = Double.parseDouble(price.getText().trim().replace(",", ""));
        } catch (NumberFormatException ex) {
            error.setText("Enter a valid price.");
            return false;
        }
        if (itemCode.isEmpty() || itemName.isEmpty()) {
            error.setText("Code and name are required.");
            return false;
        }
        if (itemPrice < 0) {
            error.setText("Price cannot be negative.");
            return false;
        }

        CashRegister register = Main.instance().getCashRegister();
        if (editing == null) {

            if (register.isCodeTaken(itemCode)) {
                error.setText("That item code already exists.");
                return false;
            }
            Product created = Product.build(category.getValue(), itemCode, itemName, itemPrice);
            created.setAvailable(available.isSelected());
            register.addMenuItem(created);
        } else {

            editing.setName(itemName);
            editing.setPrice(itemPrice);
            editing.setAvailable(available.isSelected());
        }
        return true;
    }
}
