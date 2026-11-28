package com.cafe.menuordering.data;

public interface DiscountRule {

    String getName();

    double getDiscount(double subtotal);

    // Student / Senior discounts need an ID number, vouchers do not.
    default boolean requiresId() {
        return false;
    }
}
