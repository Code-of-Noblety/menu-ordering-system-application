package com.cafe.menuordering.data;

import com.cafe.menuordering.tools.InputCheck;

// Who the order is for. Instances can only be made through of(), which checks every field.
public final class CustomerInfo {

    private final String name;
    private final int age;
    private final String mobile;
    private final String email;
    private final String discountId;

    private CustomerInfo(String name, int age, String mobile, String email, String discountId) {
        this.name = name;
        this.age = age;
        this.mobile = mobile;
        this.email = email;
        this.discountId = discountId;
    }

    public static CustomerInfo of(String name, String age, String mobile, String email,
            String discountId, boolean idRequired) {
        failIfNotNull(InputCheck.checkName(name));
        failIfNotNull(InputCheck.checkAge(age));
        failIfNotNull(InputCheck.checkMobile(mobile));
        failIfNotNull(InputCheck.checkEmail(email));
        if (idRequired) {
            failIfNotNull(InputCheck.checkIdNumber(discountId));
        }
        String id = discountId == null ? "" : discountId.trim();
        return new CustomerInfo(name.trim(), Integer.parseInt(age.trim()),
                InputCheck.cleanMobile(mobile), email == null ? "" : email.trim(), id);
    }

    private static void failIfNotNull(String problem) {
        if (problem != null) {
            throw new IllegalArgumentException(problem);
        }
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getMobile() {
        return mobile;
    }

    // 09171234567 -> 0917***4567, used on the receipt
    public String getMaskedMobile() {
        return mobile.substring(0, 4) + "***" + mobile.substring(7);
    }

    public String getEmail() {
        return email;
    }

    public String getDiscountId() {
        return discountId;
    }
}
