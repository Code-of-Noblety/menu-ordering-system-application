package com.cafe.menuordering.screens;

import com.cafe.menuordering.Main;
import com.cafe.menuordering.data.CustomerOrder;
import com.cafe.menuordering.data.DiscountRule;
import com.cafe.menuordering.data.NoDiscount;
import com.cafe.menuordering.data.OrderLine;
import com.cafe.menuordering.data.PercentOff;
import com.cafe.menuordering.data.PromoCode;
import com.cafe.menuordering.tools.PesoFormat;
import com.cafe.menuordering.widgets.UiHelper;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class CartController {

    @FXML private VBox itemList;
    @FXML private ComboBox<DiscountRule> discountPicker;
    @FXML private TextField promoField;
    @FXML private Label promoMessage;
    @FXML private Label subtotalLabel;
    @FXML private Label discountNameLabel;
    @FXML private Label discountAmountLabel;
    @FXML private Label vatLabel;
    @FXML private Label totalLabel;
    @FXML private Button chargeButton;

    private final Main app = Main.instance();

    private final DiscountRule noDiscount = new NoDiscount();
    private final DiscountRule seniorDiscount = new PercentOff("Student / Senior 20%", 0.20);

    private String buttonWord = "Charge";
    private Runnable chargeAction = () -> { };
    private Runnable afterChange;

    private boolean updatingPicker;

    @FXML
    private void initialize() {
        discountPicker.getItems().addAll(noDiscount, seniorDiscount);

        discountPicker.setConverter(new StringConverter<DiscountRule>() {
            @Override
            public String toString(DiscountRule rule) {
                if (rule == null) {
                    return "";
                }
                return rule.getName();
            }

            @Override
            public DiscountRule fromString(String text) {
                return null;
            }
        });

        discountPicker.valueProperty().addListener((observable, oldRule, newRule) -> {
            if (updatingPicker || newRule == null) {
                return;
            }
            order().setDiscount(newRule);
            promoField.clear();
            promoMessage.setText("");
            refresh();
        });

        refresh();
    }

    public void configure(String buttonWord, Runnable onCharge, Runnable onChanged) {
        this.buttonWord = buttonWord;
        this.chargeAction = onCharge;
        this.afterChange = onChanged;
        refresh();
    }

    private CustomerOrder order() {
        return app.getCashRegister().getActiveOrder();
    }

    @FXML
    private void onClearCart() {
        order().clearLines();
        order().setDiscount(new NoDiscount());
        promoField.clear();
        promoMessage.setText("");
        refresh();
    }

    @FXML
    private void onApplyPromo() {
        if (promoField.getText().isBlank()) {
            return;
        }
        Optional<PromoCode> promo = PromoCode.fromCode(promoField.getText());
        if (promo.isPresent()) {
            order().setDiscount(promo.get());
            promoMessage.setText("Voucher " + promo.get().getCode() + " applied.");
            promoMessage.getStyleClass().setAll("label", "success-text");
        } else {
            promoMessage.setText("Invalid voucher code.");
            promoMessage.getStyleClass().setAll("label", "error-text");
        }
        refresh();
    }

    @FXML
    private void onChargeClicked() {
        chargeAction.run();
    }

    public void refresh() {
        CustomerOrder order = order();
        showLines(order);
        showDiscountInPicker(order);
        showTotals(order);
        if (afterChange != null) {
            afterChange.run();
        }
    }

    private void showLines(CustomerOrder order) {
        itemList.getChildren().clear();

        if (order.getItems().isEmpty()) {
            Label emptyText = UiHelper.label("No items yet. Tap an item to add it.", "subtext");
            emptyText.setPadding(new Insets(24, 0, 0, 0));
            itemList.getChildren().add(emptyText);
            return;
        }

        for (OrderLine line : order.getItems()) {
            itemList.getChildren().add(buildLineRow(line));
        }
    }

    private void showDiscountInPicker(CustomerOrder order) {
        updatingPicker = true;
        if (order.getDiscount() instanceof PromoCode) {

            discountPicker.getSelectionModel().clearSelection();
        } else if (order.getDiscount() instanceof PercentOff) {
            discountPicker.getSelectionModel().select(seniorDiscount);
        } else {
            discountPicker.getSelectionModel().select(noDiscount);
        }
        updatingPicker = false;
    }

    private void showTotals(CustomerOrder order) {
        double discountAmount = order.getDiscountValue();

        subtotalLabel.setText(PesoFormat.format(order.getSubTotal()));
        if (discountAmount > 0) {
            discountNameLabel.setText("Discount (" + order.getDiscount().getName() + ")");
            discountAmountLabel.setText("-" + PesoFormat.format(discountAmount));
        } else {
            discountNameLabel.setText("Discount");
            discountAmountLabel.setText(PesoFormat.format(0));
        }
        vatLabel.setText(PesoFormat.format(order.getTaxAmount()));
        totalLabel.setText(PesoFormat.format(order.getGrandTotal()));

        chargeButton.setText(buttonWord + " " + PesoFormat.format(order.getGrandTotal()));
        chargeButton.setDisable(order.getItems().isEmpty());
    }

    private Node buildLineRow(OrderLine line) {

        HBox topRow = new HBox(8,
                UiHelper.label(line.getProduct().getName(), "bold-text"),
                UiHelper.spacer(),
                UiHelper.label(PesoFormat.format(line.getLineTotal()), "bold-text"));
        topRow.setAlignment(Pos.CENTER_LEFT);

        HBox bottomRow = new HBox(8,
                buildNoteLabel(line),
                UiHelper.spacer(),
                buildQuantityBox(line),
                buildRemoveButton(line));
        bottomRow.setAlignment(Pos.CENTER_LEFT);

        VBox row = new VBox(6);
        row.getStyleClass().add("cart-row");
        row.getChildren().addAll(topRow, bottomRow);
        return row;
    }

    private Label buildNoteLabel(OrderLine line) {
        Label noteLabel;
        if (line.getNote().isEmpty()) {
            noteLabel = UiHelper.label("+ Add note", "link-text");
        } else {
            noteLabel = UiHelper.label(line.getNote(), "subtext");
        }
        noteLabel.setCursor(Cursor.HAND);
        noteLabel.setOnMouseClicked(e -> editNote(line));
        return noteLabel;
    }

    private HBox buildQuantityBox(OrderLine line) {
        Button minusButton = UiHelper.iconButton("minus");
        Button plusButton = UiHelper.iconButton("plus");
        Label quantityLabel = UiHelper.label(String.valueOf(line.getQuantity()), "bold-text");

        minusButton.setOnAction(e -> {
            if (line.getQuantity() <= 1) {

                order().dropLine(line);
            } else {
                line.setQuantity(line.getQuantity() - 1);
            }
            refresh();
        });

        plusButton.setOnAction(e -> {
            if (!line.getProduct().isAvailable()) {
                UiHelper.showInfo(app, "Out of stock",
                        line.getProduct().getName() + " is currently unavailable.");
                return;
            }
            line.setQuantity(line.getQuantity() + 1);
            refresh();
        });

        HBox box = new HBox(10, minusButton, quantityLabel, plusButton);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("quantity-stepper");
        return box;
    }

    private Button buildRemoveButton(OrderLine line) {
        Button removeButton = UiHelper.iconButton("x");
        removeButton.setOnAction(e -> {
            order().dropLine(line);
            refresh();
        });
        return removeButton;
    }

    private void editNote(OrderLine line) {
        TextInputDialog dialog = new TextInputDialog(line.getNote());
        dialog.initOwner(app.getWindow());
        dialog.setTitle("Special note");
        dialog.setHeaderText("Note for " + line.getProduct().getName());
        dialog.setContentText("e.g. Less ice:");
        dialog.getDialogPane().getStylesheets().add(app.getStylesheetUrl());

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            line.setNote(result.get());
            refresh();
        }
    }
}
