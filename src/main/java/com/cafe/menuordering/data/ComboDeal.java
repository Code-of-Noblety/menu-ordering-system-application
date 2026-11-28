package com.cafe.menuordering.data;

import java.util.ArrayList;
import java.util.List;

public class ComboDeal extends Product {

    private final List<Product> parts = new ArrayList<>();

    public ComboDeal(String code, String name, double price) {
        super(code, name, price, Category.COMBOS);
    }

    public ComboDeal addPart(Product item) {
        parts.add(item);
        return this;
    }

    public List<Product> getParts() {
        return parts;
    }

    @Override
    public String getKindName() {
        return "Combo";
    }

    @Override
    public String describe() {
        if (parts.isEmpty()) {
            return getName() + " (combo)";
        }
        String text = getName() + ": ";
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                text = text + " + ";
            }
            text = text + parts.get(i).getName();
        }
        return text;
    }
}
