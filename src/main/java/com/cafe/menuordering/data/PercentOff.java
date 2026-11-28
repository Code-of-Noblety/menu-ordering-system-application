package com.cafe.menuordering.data;

import com.cafe.menuordering.tools.PesoFormat;

public class PercentOff implements DiscountRule {

    private final String name;
    private final double rate;

    public PercentOff(String name, double rate) {
        this.name = name;
        this.rate = rate;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean requiresId() {
        return true;
    }

    @Override
    public double getDiscount(double subtotal) {
        double discount = subtotal * rate;

        return PesoFormat.roundMoney(Math.min(subtotal, discount));
    }
}
