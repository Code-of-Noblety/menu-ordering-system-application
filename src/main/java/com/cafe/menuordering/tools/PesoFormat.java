package com.cafe.menuordering.tools;

import java.util.Locale;

public final class PesoFormat {

    private PesoFormat() {
    }

    public static double roundMoney(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    public static String format(double amount) {
        return String.format(Locale.US, "₱%,.2f", amount);
    }

    public static String formatPlain(double amount) {
        return String.format(Locale.US, "%,.2f", amount);
    }
}
