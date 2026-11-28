package com.cafe.menuordering.data;

public class NoDiscount implements DiscountRule {

    @Override
    public String getName() {
        return "No discount";
    }

    @Override
    public double getDiscount(double subtotal) {
        return 0;
    }
}
