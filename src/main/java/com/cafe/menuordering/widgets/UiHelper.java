package com.cafe.menuordering.widgets;

import com.cafe.menuordering.Main;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public final class UiHelper {

    private UiHelper() {
    }

    public static Label label(String text, String... styleClasses) {
        Label label = new Label(text);
        label.getStyleClass().addAll(styleClasses);
        return label;
    }

    public static Label statusPill(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().addAll("status-pill", styleClass);
        return label;
    }

    public static Region spacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        VBox.setVgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    public static Button primaryButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("button-dark");
        return button;
    }

    public static Button outlineButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("button-outline");
        return button;
    }

    public static Button iconButton(String icon) {
        Button button = new Button();
        button.setGraphic(Icons.create(icon, 12, Icons.INK));
        button.getStyleClass().add("icon-button");
        return button;
    }

    public static void showInfo(Main app, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(app.getWindow());
        alert.setTitle("Cafe Ordering System");
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.getDialogPane().getStylesheets().add(app.getStylesheetUrl());
        alert.showAndWait();
    }

    public static boolean confirm(Main app, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message,
                ButtonType.YES, ButtonType.NO);
        alert.initOwner(app.getWindow());
        alert.setTitle("Cafe Ordering System");
        alert.setHeaderText(header);
        alert.getDialogPane().getStylesheets().add(app.getStylesheetUrl());

        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && answer.get() == ButtonType.YES;
    }
}
