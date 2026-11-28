package com.cafe.menuordering.data;

public class FoodProduct extends Product {

    public FoodProduct(String code, String name, double price, Category category) {
        super(code, name, price, category);
    }

    @Override
    public String getKindName() {
        return "Food";
    }

    @Override
    public String describe() {
        return getName() + " (food)";
    }
}
