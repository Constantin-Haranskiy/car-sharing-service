package com.car.service.core.util;

import com.car.service.core.dto.CreatePaymentDto;
import com.car.service.core.dto.PaymentDto;
import com.car.service.core.model.Payment;
import com.car.service.core.model.PaymentStatus;
import com.car.service.core.model.PaymentType;
import java.math.BigDecimal;

public class PaymentDataFactory {
    public static final Long PAYED_PAYMENT_ID = 1L;
    public static final String PAYED_PAYMENT_SESSION_ID = "session_1";
    public static final String PAYMENTS_URI = "/payments";
    public static final String SUCCESS_SESSION_URI_TEMPLATE = "/payments/success/%s";
    public static final String CANCEL_SESSION_URI_TEMPLATE = "/payments/cancel/%s";
    public static final String SESSION_URI = "http://example.com";

    public static Payment payedPayment() {
        Payment payment = new Payment();
        payment.setId(PAYED_PAYMENT_ID);
        payment.setType(PaymentType.PAYMENT);
        payment.setStatus(PaymentStatus.PAYED);
        payment.setAmountToPay(BigDecimal.valueOf(5.99));
        payment.setSessionUrl(SESSION_URI);
        payment.setSessionId(PAYED_PAYMENT_SESSION_ID);
        payment.setRental(RentalDataFactory.returnedOnTimeRental());

        return payment;
    }

    public static PaymentDto payedPaymentDto() {
        return toPaymentDto(payedPayment());
    }

    public static PaymentDto toPaymentDto(Payment payment) {
        PaymentDto paymentDto = new PaymentDto();
        paymentDto.setId(payment.getId());
        paymentDto.setAmountToPay(payment.getAmountToPay());
        paymentDto.setStatus(payment.getStatus());
        paymentDto.setSessionUrl(payment.getSessionUrl());
        paymentDto.setRentalId(payment
                .getRental()
                .getId());
        paymentDto.setSessionId(payment.getSessionId());

        return paymentDto;
    }

    public static CreatePaymentDto toCreatePaymentDto(Payment payment) {
        CreatePaymentDto requestDto = new CreatePaymentDto();
        requestDto.setRentalId(payment
                .getRental()
                .getId());

        return requestDto;
    }
}