package com.car.service.core.model;

import lombok.Getter;

@Getter
public enum StripePaymentStatus {
    UNPAID("unpaid"), PAID("paid");
    private final String value;

    StripePaymentStatus(String value) {
        this.value = value;
    }
}
