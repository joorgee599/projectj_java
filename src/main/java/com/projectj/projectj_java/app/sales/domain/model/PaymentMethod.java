package com.projectj.projectj_java.app.sales.domain.model;

import java.util.Arrays;

public enum PaymentMethod {
    CASH,
    CARD,
    TRANSFER;

    public static PaymentMethod fromValue(String value) {
        if (value == null) {
            return null;
        }

        return Arrays.stream(values())
                .filter(method -> method.name().equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(value));
    }
}