package com.cafe.menuordering.widgets;

import javafx.beans.property.BooleanProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class StockToggle extends StackPane {

    private final BooleanProperty value;

    public StockToggle(BooleanProperty value) {
        this.value = value;

        getStyleClass().add("stock-toggle");
        setPrefSize(40, 22);
        setMinSize(40, 22);
        setMaxSize(40, 22);
        setPadding(new Insets(2));
        setCursor(Cursor.HAND);

        Circle knob = new Circle(9, Color.WHITE);
        getChildren().add(knob);

        updateLook();
        value.addListener((observable, oldValue, newValue) -> updateLook());
        setOnMouseClicked(e -> value.set(!value.get()));
    }

    private void updateLook() {
        if (value.get()) {
            setAlignment(Pos.CENTER_RIGHT);
            if (!getStyleClass().contains("stock-toggle-on")) {
                getStyleClass().add("stock-toggle-on");
            }
        } else {
            setAlignment(Pos.CENTER_LEFT);
            getStyleClass().remove("stock-toggle-on");
        }
    }
}
