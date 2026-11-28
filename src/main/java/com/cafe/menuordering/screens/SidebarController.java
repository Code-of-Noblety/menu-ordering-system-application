package com.cafe.menuordering.screens;

import com.cafe.menuordering.Main;
import com.cafe.menuordering.widgets.Icons;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class SidebarController {

    private static final Color SELECTED_COLOR = Color.web("#1F5AA6");

    @FXML private StackPane logo;
    @FXML private StackPane orderIcon;
    @FXML private StackPane menuIcon;
    @FXML private StackPane salesIcon;
    @FXML private StackPane logoutIcon;
    @FXML private VBox tabOrder;
    @FXML private VBox tabMenu;
    @FXML private VBox tabSales;
    @FXML private VBox tabLogout;

    @FXML
    private void initialize() {
        logo.getChildren().setAll(Icons.create("cup", 20, Icons.WHITE));
        highlightTab("");
    }

    public void highlightTab(String name) {
        styleTab(tabOrder, orderIcon, "order", "Orders", name);
        styleTab(tabMenu, menuIcon, "list", "Menu", name);
        styleTab(tabSales, salesIcon, "chart", "Sales", name);
        styleTab(tabLogout, logoutIcon, "logout", "Log out", name);
    }

    private void styleTab(VBox tab, StackPane iconHolder, String icon,
                      String tabName, String activeName) {
        boolean isActive = tabName.equals(activeName);

        Color iconColor;
        if (isActive) {
            iconColor = SELECTED_COLOR;
        } else {
            iconColor = Icons.GREY;
        }
        iconHolder.getChildren().setAll(Icons.create(icon, 20, iconColor));

        if (isActive) {
            if (!tab.getStyleClass().contains("sidebar-item-selected")) {
                tab.getStyleClass().add("sidebar-item-selected");
            }
        } else {
            tab.getStyleClass().remove("sidebar-item-selected");
        }
    }

    @FXML
    private void onTabOrder() {
        Main.instance().showCashier();
    }

    @FXML
    private void onTabMenu() {
        Main.instance().showAdminMenu();
    }

    @FXML
    private void onTabSales() {
        Main.instance().showDailySales();
    }

    @FXML
    private void onTabLogout() {
        Main.instance().showStart();
    }
}
