package com.cafe.menuordering.widgets;

import com.cafe.menuordering.Main;
import com.cafe.menuordering.data.Product;
import com.cafe.menuordering.data.Category;
import com.cafe.menuordering.tools.PesoFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class MenuGrid {

    private final Main app;
    private final boolean kiosk;
    private final Consumer<Product> onAdd;

    private final FlowPane flow = new FlowPane(16, 16);
    private final ScrollPane scroll = new ScrollPane(flow);

    private Category selected;
    private String search = "";

    public MenuGrid(Main app, boolean kiosk, Consumer<Product> onAdd) {
        this.app = app;
        this.kiosk = kiosk;
        this.onAdd = onAdd;

        flow.setPadding(new Insets(2));
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("plain-scroll");

        app.getCashRegister().getMenuItems().addListener(
                (ListChangeListener<Product>) change -> refresh());
        refresh();
    }

    public ScrollPane getView() {
        return scroll;
    }

    public void setSearchText(String text) {
        if (text == null) {
            search = "";
        } else {
            search = text.trim().toLowerCase();
        }
        refresh();
    }

    public void showCategory(Category category) {
        selected = category;
        refresh();
    }

    public Node buildCategoryBar(boolean vertical) {
        ToggleGroup group = new ToggleGroup();

        Pane bar;
        if (vertical) {
            bar = new VBox(12);
        } else {
            bar = new HBox(8);
        }

        List<Category> buttons = new ArrayList<>();
        if (!vertical) {
            buttons.add(null);
        }
        buttons.addAll(Arrays.asList(Category.values()));

        for (Category category : buttons) {
            bar.getChildren().add(buildCategoryButton(category, group, vertical));
        }

        group.selectedToggleProperty().addListener((observable, oldChoice, newChoice) -> {
            onCategoryPicked(oldChoice, newChoice);
        });
        group.getToggles().get(0).setSelected(true);
        return bar;
    }

    private ToggleButton buildCategoryButton(Category category, ToggleGroup group,
                                             boolean vertical) {
        String text;
        if (category == null) {
            text = "All";
        } else {
            text = category.getLabel();
        }

        ToggleButton button = new ToggleButton(text);
        button.setUserData(category);
        button.setToggleGroup(group);

        if (vertical) {
            styleBigButton(button, category);
        } else {
            button.getStyleClass().add("filter-chip");
        }
        return button;
    }

    private void styleBigButton(ToggleButton button, Category category) {
        button.getStyleClass().add("category-button");
        button.setContentDisplay(ContentDisplay.TOP);
        button.setGraphicTextGap(8);
        button.setPrefWidth(116);
        button.setMinWidth(116);
        button.setGraphic(Icons.create(iconName(category), 28, Icons.INK));

        button.selectedProperty().addListener((observable, wasSelected, isSelected) -> {
            Color iconColor;
            if (isSelected) {
                iconColor = Icons.WHITE;
            } else {
                iconColor = Icons.INK;
            }
            button.setGraphic(Icons.create(iconName(category), 28, iconColor));
        });
    }

    private void onCategoryPicked(Toggle oldChoice, Toggle newChoice) {
        if (newChoice == null) {

            if (oldChoice != null) {
                oldChoice.setSelected(true);
            }
        } else {
            showCategory((Category) newChoice.getUserData());
        }
    }

    public void refresh() {
        flow.getChildren().clear();
        for (Product item : app.getCashRegister().getMenuItems()) {
            if (matchesFilter(item)) {
                flow.getChildren().add(card(item));
            }
        }
        if (flow.getChildren().isEmpty()) {
            flow.getChildren().add(UiHelper.label("No items found.", "subtext"));
        }
    }

    private boolean matchesFilter(Product item) {
        if (selected != null && item.getCategory() != selected) {
            return false;
        }
        if (search.isEmpty()) {
            return true;
        }
        boolean nameMatches = item.getName().toLowerCase().contains(search);
        boolean codeMatches = item.getCode().toLowerCase().contains(search);
        return nameMatches || codeMatches;
    }

    private Node card(Product item) {
        boolean inStock = item.isAvailable();

        double cardWidth;
        double spacing;
        if (kiosk) {
            cardWidth = 236;
            spacing = 10;
        } else {
            cardWidth = 186;
            spacing = 6;
        }

        VBox card = new VBox(spacing);
        card.getStyleClass().add("item-card");
        if (kiosk) {
            card.getStyleClass().add("item-card-kiosk");
        } else {
            card.getStyleClass().add("item-card-cashier");
        }
        if (!inStock) {
            card.getStyleClass().add("item-card-soldout");
        }
        card.setPrefWidth(cardWidth);
        card.setMinWidth(cardWidth);
        card.setMaxWidth(cardWidth);
        card.setCursor(Cursor.HAND);

        Tooltip.install(card, new Tooltip(item.describe()));

        card.getChildren().add(buildIconTile(item));
        if (!kiosk) {
            card.getChildren().add(UiHelper.label(item.getCode(), "faint-text"));
        }
        if (kiosk) {
            card.getChildren().add(UiHelper.label(item.getName(), "kiosk-item-name"));
        } else {
            card.getChildren().add(UiHelper.label(item.getName(), "bold-text"));
        }
        card.getChildren().add(buildPriceRow(item, inStock));

        card.setOnMouseClicked(e -> {
            if (!item.isAvailable()) {
                UiHelper.showInfo(app, "Out of stock",
                        item.getName() + " is currently unavailable.");
                return;
            }
            onAdd.accept(item);
        });
        return card;
    }

    private StackPane buildIconTile(Product item) {
        String tone = tone(item.getCategory());

        double iconSize;
        double height;
        if (kiosk) {
            iconSize = 44;
            height = 112;
        } else {
            iconSize = 34;
            height = 84;
        }

        StackPane iconTile = new StackPane(
                Icons.create(iconName(item.getCategory()), iconSize, toneColor(tone)));
        iconTile.getStyleClass().addAll("icon-tile", "icon-tile-" + tone);
        iconTile.setMinHeight(height);
        iconTile.setPrefHeight(height);
        return iconTile;
    }

    private HBox buildPriceRow(Product item, boolean inStock) {
        String priceStyle;
        if (kiosk) {
            priceStyle = "price-text-kiosk";
        } else {
            priceStyle = "price-text";
        }

        Label priceLabel = UiHelper.label(PesoFormat.format(item.getPrice()), priceStyle);
        HBox row = new HBox(priceLabel, UiHelper.spacer());
        row.setAlignment(Pos.CENTER_LEFT);

        if (inStock && kiosk) {
            StackPane plusCircle = new StackPane(Icons.create("plus", 20, Icons.WHITE));
            plusCircle.getStyleClass().add("add-circle");
            plusCircle.setMinSize(40, 40);
            plusCircle.setPrefSize(40, 40);
            plusCircle.setMaxSize(40, 40);
            row.getChildren().add(plusCircle);
        } else if (inStock) {
            row.getChildren().add(UiHelper.statusPill("Available", "status-available"));
        } else {
            row.getChildren().add(UiHelper.statusPill("Sold out", "status-soldout"));
        }
        return row;
    }

    private static String tone(Category category) {
        switch (category) {
            case DRINKS:
                return "blue";
            case COMBOS:
                return "violet";
            default:
                return "amber";
        }
    }

    private static Color toneColor(String tone) {
        switch (tone) {
            case "blue":
                return Icons.BLUE;
            case "violet":
                return Icons.VIOLET;
            default:
                return Icons.AMBER;
        }
    }

    private static String iconName(Category category) {
        if (category == null) {
            return "list";
        }
        switch (category) {
            case DRINKS:
                return "cup";
            case DESSERTS:
                return "cake";
            case COMBOS:
                return "box";
            default:
                return "plate";
        }
    }
}
