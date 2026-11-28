package com.cafe.menuordering.data;

import com.cafe.menuordering.tools.PesoFormat;
import java.util.Locale;
import java.util.Optional;

public class PromoCode implements DiscountRule {

    private final String code;
    private final double value;
    private final boolean percent;

    public PromoCode(String code, double value, boolean percent) {
        this.code = code;
        this.value = value;
        this.percent = percent;
    }

    public static Optional<PromoCode> fromCode(String typedText) {
        if (typedText == null) {
            return Optional.empty();
        }
        String text = typedText.trim().toUpperCase(Locale.ROOT);
        if (text.equals("PROMO10")) {
            return Optional.of(new PromoCode("PROMO10", 0.10, true));
        }
        if (text.equals("WELCOME15")) {
            return Optional.of(new PromoCode("WELCOME15", 0.15, true));
        }
        if (text.equals("SAVE50")) {
            return Optional.of(new PromoCode("SAVE50", 50, false));
        }
        return Optional.empty();
    }

    public String getCode() {
        return code;
    }

    @Override
    public String getName() {
        return "Voucher " + code;
    }

    @Override
    public double getDiscount(double subtotal) {
        double discount;
        if (percent) {
            discount = subtotal * value;
        } else {
            discount = value;
        }
        return PesoFormat.roundMoney(Math.min(subtotal, discount));
    }
}
