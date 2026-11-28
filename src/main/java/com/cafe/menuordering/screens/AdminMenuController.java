package com.cafe.menuordering.screens;

import com.cafe.menuordering.Main;
import com.cafe.menuordering.data.Product;
import com.cafe.menuordering.data.Category;
import com.cafe.menuordering.tools.PesoFormat;
import com.cafe.menuordering.widgets.Icons;
import com.cafe.menuordering.widgets.ProductDialog;
import com.cafe.menuordering.widgets.StockToggle;
import com.cafe.menuordering.widgets.UiHelper;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;

public class AdminMenuController {

    @FXML private SidebarController sidebarController;
    @FXML private ToggleGroup categoryFilter;
    @FXML private Button addItemButton;
    @FXML private TableView<Product> menuTable;
    @FXML private TableColumn<Product, String> codeCol;
    @FXML private TableColumn<Product, String> nameCol;
    @FXML private TableColumn<Product, String> categoryCol;
    @FXML private TableColumn<Product, Number> priceCol;
    @FXML private TableColumn<Product, Boolean> stockCol;
    @FXML private TableColumn<Product, Void> actionCol;

    private final Main app = Main.instance();

    private FilteredList<Product> visibleItems;

    @FXML
    private void initialize() {
        sidebarController.highlightTab("Menu");
        addItemButton.setGraphic(Icons.create("plus", 18, Icons.WHITE));
        menuTable.setPlaceholder(UiHelper.label("No items.", "subtext"));

        visibleItems = new FilteredList<>(app.getCashRegister().getMenuItems(), product -> true);
        menuTable.setItems(visibleItems);

        categoryFilter.selectedToggleProperty().addListener((observable, oldChoice, newChoice) -> {
            if (newChoice == null && oldChoice != null) {
                oldChoice.setSelected(true);
            }
        });

        setupTextColumns();
        setupCategoryColumn();
        setupPriceColumn();
        setupStockColumn();
        setupActionColumn();
    }

    private void setupTextColumns() {
        codeCol.setCellValueFactory(cell -> cell.getValue().codeProperty());
        nameCol.setCellValueFactory(cell -> cell.getValue().nameProperty());
    }

    private void setupCategoryColumn() {
        categoryCol.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(cell.getValue().getCategory().getLabel()));

        categoryCol.setCellFactory(column -> new TableCell<Product, String>() {
            @Override
            protected void updateItem(String categoryName, boolean empty) {
                super.updateItem(categoryName, empty);
                setText(null);
                if (empty || categoryName == null) {
                    setGraphic(null);
                } else {
                    setGraphic(UiHelper.statusPill(categoryName, "status-pill-neutral"));
                }
            }
        });
    }

    private void setupPriceColumn() {
        priceCol.setCellValueFactory(cell -> cell.getValue().priceProperty());

        priceCol.setCellFactory(column -> new TableCell<Product, Number>() {
            @Override
            protected void updateItem(Number price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(PesoFormat.format(price.doubleValue()));
                }
                setStyle("-fx-font-weight: bold;");
            }
        });
    }

    private void setupStockColumn() {
        stockCol.setCellValueFactory(cell -> cell.getValue().availableProperty());

        stockCol.setCellFactory(column -> new TableCell<Product, Boolean>() {
            @Override
            protected void updateItem(Boolean isAvailable, boolean empty) {
                super.updateItem(isAvailable, empty);

                Product product = null;
                if (!empty && getTableRow() != null) {
                    product = getTableRow().getItem();
                }
                if (product == null) {
                    setGraphic(null);
                    return;
                }

                Label statusLabel = new Label();
                statusLabel.textProperty().bind(Bindings.when(product.availableProperty())
                        .then("In stock")
                        .otherwise("Sold out"));
                statusLabel.getStyleClass().add("bold-text");

                HBox box = new HBox(10, new StockToggle(product.availableProperty()), statusLabel);
                box.setAlignment(Pos.CENTER_LEFT);
                setGraphic(box);
            }
        });
    }

    private void setupActionColumn() {
        actionCol.setCellFactory(column -> new TableCell<Product, Void>() {
            private final Button editButton = UiHelper.outlineButton("Edit");

            {
                editButton.getStyleClass().add("button-small");
                editButton.setGraphic(Icons.create("edit", 14, Icons.INK));
                editButton.setOnAction(e -> {
                    Product product = null;
                    if (getTableRow() != null) {
                        product = getTableRow().getItem();
                    }
                    if (product != null) {
                        ProductDialog.show(app, product);
                        menuTable.refresh();
                    }
                });
            }

            @Override
            protected void updateItem(Void nothing, boolean empty) {
                super.updateItem(nothing, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(editButton);
                }
            }
        });
    }

    @FXML
    private void onAdd() {
        ProductDialog.show(app, null);
    }

    @FXML
    private void onPickCategory() {
        Toggle chosen = categoryFilter.getSelectedToggle();
        String label = "All";
        if (chosen != null) {
            label = ((ToggleButton) chosen).getText();
        }

        Category selected = null;
        for (Category category : Category.values()) {
            if (category.getLabel().equals(label)) {
                selected = category;
            }
        }

        Category wanted = selected;
        visibleItems.setPredicate(product -> wanted == null || product.getCategory() == wanted);
    }
}
