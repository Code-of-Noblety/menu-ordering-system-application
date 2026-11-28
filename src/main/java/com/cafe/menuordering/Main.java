package com.cafe.menuordering;

import com.cafe.menuordering.core.CashRegister;
import com.cafe.menuordering.widgets.ViewLoader;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class Main extends Application {

    private static Main instance;

    private final CashRegister register = CashRegister.getInstance();
    private Stage window;
    private Scene scene;
    private String stylesheet;

    public static Main instance() {
        return instance;
    }

    @Override
    public void start(Stage primaryStage) {
        instance = this;
        this.window = primaryStage;
        this.stylesheet = getClass().getResource("/style.css").toExternalForm();

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double width = Math.min(1280, screen.getWidth());
        double height = Math.min(800, screen.getHeight());

        scene = new Scene(new StackPane(), width, height);
        scene.getStylesheets().add(stylesheet);

        window.setTitle("Cafe Ordering System");
        window.setMinWidth(Math.min(1100, width));
        window.setMinHeight(Math.min(680, height));
        window.getIcons().add(new javafx.scene.image.Image(getClass().getResourceAsStream("/kioskpos-icon.png")));
        window.setScene(scene);
        showStart();
        window.show();
    }

    public CashRegister getCashRegister() {
        return register;
    }

    public Stage getWindow() {
        return window;
    }

    public String getStylesheetUrl() {
        return stylesheet;
    }

    private void show(String fxmlName) {
        Parent root = ViewLoader.load(fxmlName).getRoot();
        scene.setRoot(root);
    }

    public void showStart() {
        show("StartView");
    }

    public void showKiosk() {
        show("KioskView");
    }

    public void showCashier() {
        show("CashierView");
    }

    public void showAdminMenu() {
        show("AdminMenuView");
    }

    public void showDailySales() {
        show("DailySalesView");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
