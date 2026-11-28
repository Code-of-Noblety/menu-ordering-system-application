package com.cafe.menuordering.data;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public abstract class Product {

    private final StringProperty code = new SimpleStringProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final DoubleProperty price = new SimpleDoubleProperty();
    private final BooleanProperty available = new SimpleBooleanProperty(true);
    private final Category category;

    protected Product(String code, String name, double price, Category category) {
        this.code.set(code);
        this.name.set(name);
        this.price.set(price);
        this.category = category;
    }

    public static Product build(Category category, String code, String name, double price) {
        switch (category) {
            case DRINKS:
                return new DrinkProduct(code, name, price);
            case COMBOS:
                return new ComboDeal(code, name, price);
            case DESSERTS:
                return new FoodProduct(code, name, price, Category.DESSERTS);
            default:
                return new FoodProduct(code, name, price, Category.MEALS);
        }
    }

    public abstract String getKindName();

    public abstract String describe();

    public String getCode() {
        return code.get();
    }

    public StringProperty codeProperty() {
        return code;
    }

    public String getName() {
        return name.get();
    }

    public void setName(String newName) {
        name.set(newName);
    }

    public StringProperty nameProperty() {
        return name;
    }

    public double getPrice() {
        return price.get();
    }

    public void setPrice(double newPrice) {
        price.set(newPrice);
    }

    public DoubleProperty priceProperty() {
        return price;
    }

    public boolean isAvailable() {
        return available.get();
    }

    public void setAvailable(boolean isAvailable) {
        available.set(isAvailable);
    }

    public BooleanProperty availableProperty() {
        return available;
    }

    public Category getCategory() {
        return category;
    }

    @Override
    public String toString() {
        return getName();
    }
}
