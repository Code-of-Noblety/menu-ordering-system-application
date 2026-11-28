package com.cafe.menuordering.screens;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.text.Font;

public class ReceiptController {

    @FXML private TextArea receiptArea;

    @FXML
    private void initialize() {

        receiptArea.setFont(Font.font("Monospaced", 13));
    }

    public void setText(String text) {
        receiptArea.setText(text);
        receiptArea.setPrefRowCount(text.split("\n").length + 1);
    }
}
