package com.cafe.menuordering.data;

public enum Category {
    MEALS("Meals"),
    DRINKS("Drinks"),
    DESSERTS("Desserts"),
    COMBOS("Combos");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
