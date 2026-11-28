package com.cafe.menuordering.data;

public interface DiscountRule {

    String getName();

    double getDiscount(double subtotal);
}
