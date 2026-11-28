package com.cafe.menuordering.data;

public class DrinkProduct extends Product {

    public DrinkProduct(String code, String name, double price) {
        super(code, name, price, Category.DRINKS);
    }

    @Override
    public String getKindName() {
        return "Beverage";
    }

    @Override
    public String describe() {
        return getName() + " (beverage)";
    }
}
