package com.cafe.menuordering.tools;

import java.util.regex.Pattern;

// Every check returns null when the text is fine, or a short message for the user.
public final class InputCheck {

    // Youngest customer allowed to place an order. Change this one number to change the rule.
    public static final int MIN_ORDER_AGE = 12;
    public static final int MAX_AGE = 120;

    private static final Pattern NAME = Pattern.compile("^\\p{L}[\\p{L} .'-]{1,49}$");
    private static final Pattern MOBILE = Pattern.compile("^(09\\d{9}|\\+639\\d{9})$");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern ID_NUMBER = Pattern.compile("^[A-Za-z0-9-]{4,20}$");

    private InputCheck() {
    }

    public static String checkName(String text) {
        String name = text == null ? "" : text.trim();
        if (name.isEmpty()) {
            return "Name is required.";
        }
        if (!NAME.matcher(name).matches() || countLetters(name) < 2) {
            return "Use letters only (2 to 50 characters).";
        }
        return null;
    }

    public static String checkAge(String text) {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) {
            return "Age is required.";
        }
        try {
            int age = Integer.parseInt(value);
            if (age < MIN_ORDER_AGE) {
                return "Customers must be at least " + MIN_ORDER_AGE + " years old to order.";
            }
            if (age > MAX_AGE) {
                return "Age must be " + MAX_AGE + " or below.";
            }
        } catch (NumberFormatException ex) {
            return "Age must be a whole number.";
        }
        return null;
    }

    public static String checkMobile(String text) {
        String number = cleanMobile(text);
        if (number.isEmpty()) {
            return "Mobile number is required.";
        }
        if (!MOBILE.matcher(number).matches()) {
            return "Use 09XXXXXXXXX or +639XXXXXXXXX.";
        }
        return null;
    }

    // Email is optional, but if something is typed it has to look like an email.
    public static String checkEmail(String text) {
        String email = text == null ? "" : text.trim();
        if (email.isEmpty()) {
            return null;
        }
        if (email.length() > 60 || !EMAIL.matcher(email).matches()) {
            return "That email address does not look right.";
        }
        return null;
    }

    public static String checkIdNumber(String text) {
        String id = text == null ? "" : text.trim();
        if (id.isEmpty()) {
            return "ID number is required for this discount.";
        }
        if (!ID_NUMBER.matcher(id).matches()) {
            return "Use 4 to 20 letters, digits or dashes.";
        }
        return null;
    }

    // Removes spaces and dashes, and turns +639... into 09... so numbers are stored one way.
    public static String cleanMobile(String text) {
        String number = text == null ? "" : text.replace(" ", "").replace("-", "");
        if (number.startsWith("+639") && number.length() == 13) {
            number = "0" + number.substring(3);
        }
        return number;
    }

    private static int countLetters(String text) {
        int letters = 0;
        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                letters++;
            }
        }
        return letters;
    }
}
